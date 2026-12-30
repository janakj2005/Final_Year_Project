package com.healthcare.healthcare_system.service;

import java.time.LocalDate;
import com.healthcare.healthcare_system.dto.StaffDutySummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import com.healthcare.healthcare_system.dto.StaffDutyRequest;
import com.healthcare.healthcare_system.dto.StaffDutyResponse;
import com.healthcare.healthcare_system.entity.DutyStatus;
import com.healthcare.healthcare_system.entity.Facility;
import com.healthcare.healthcare_system.entity.Staff;
import com.healthcare.healthcare_system.entity.StaffDuty;
import com.healthcare.healthcare_system.entity.StaffStatus;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.StaffDutyRepository;
import com.healthcare.healthcare_system.repository.StaffRepository;
import com.healthcare.healthcare_system.repository.FacilityRepository;

@Service
public class StaffDutyService {

        private final StaffDutyRepository dutyRepository;
        private final StaffRepository staffRepository;
        private final FacilityAccessService facilityAccessService;
        private final FacilityRepository facilityRepository;

        public StaffDutyService(
                        StaffDutyRepository dutyRepository,
                        StaffRepository staffRepository,
                        FacilityAccessService facilityAccessService,
                        FacilityRepository facilityRepository) {

                this.dutyRepository = dutyRepository;
                this.staffRepository = staffRepository;
                this.facilityAccessService = facilityAccessService;
                this.facilityRepository = facilityRepository;
        }

        // =========================================================
        // ASSIGN DUTY
        // =========================================================

        @Transactional
        public StaffDutyResponse assignDuty(
                        StaffDutyRequest request) {

                Staff staff = staffRepository
                                .findById(request.getStaffId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Staff not found with id: "
                                                                + request.getStaffId()));

                Long facilityId = staff
                                .getFacility()
                                .getId();

                // Check whether logged-in user can manage this facility
                facilityAccessService
                                .validateFacilityAccess(facilityId);

                // Staff must be active
                if (staff.getStatus() != StaffStatus.ACTIVE) {
                        throw new IllegalStateException(
                                        "Duty cannot be assigned to inactive, "
                                                        + "on-leave or suspended staff");
                }

                // Shift validation
                if (!request.getShiftEnd()
                                .isAfter(request.getShiftStart())) {

                        throw new IllegalArgumentException(
                                        "Shift end time must be after shift start time");
                }

                // Prevent duplicate duty on the same date
                if (dutyRepository.existsByStaffIdAndDutyDateAndStatusNot(
                                staff.getId(),
                                request.getDutyDate(),
                                DutyStatus.CANCELLED)) {

                        throw new IllegalStateException(
                                        "Staff already has a duty assigned for this date");
                }

                StaffDuty duty = new StaffDuty();

                duty.setStaff(staff);
                duty.setFacility(staff.getFacility());

                duty.setDutyDate(
                                request.getDutyDate());

                duty.setDutyArea(
                                request.getDutyArea().trim());

                duty.setShiftStart(
                                request.getShiftStart());

                duty.setShiftEnd(
                                request.getShiftEnd());

                duty.setStatus(
                                DutyStatus.SCHEDULED);

                duty.setRemarks(
                                request.getRemarks());

                StaffDuty saved = dutyRepository.save(duty);

                return mapToResponse(saved);
        }

        // =========================================================
        // GET FACILITY DUTY ROSTER
        // =========================================================

        public List<StaffDutyResponse> getFacilityDutyRoster(
                        Long facilityId,
                        LocalDate dutyDate) {

                facilityAccessService.validateFacilityAccess(facilityId);

                return dutyRepository
                                .findByFacilityIdAndDutyDateOrderByShiftStartAsc(
                                                facilityId,
                                                dutyDate)
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =========================================================
        // STAFF CHECK-IN
        // =========================================================

        @Transactional
        public StaffDutyResponse checkIn(Long dutyId) {

                StaffDuty duty = dutyRepository
                                .findById(dutyId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Staff duty not found with id: "
                                                                + dutyId));

                facilityAccessService.validateFacilityAccess(
                                duty.getFacility().getId());

                if (duty.getStatus() != DutyStatus.SCHEDULED) {
                        throw new IllegalStateException(
                                        "Only scheduled duties can be checked in");
                }

                duty.setCheckInAt(
                                java.time.LocalDateTime.now());

                duty.setStatus(
                                DutyStatus.ON_DUTY);

                StaffDuty saved = dutyRepository.save(duty);

                return mapToResponse(saved);
        }

        // =========================================================
        // STAFF CHECK-OUT
        // =========================================================

        @Transactional
        public StaffDutyResponse checkOut(Long dutyId) {

                StaffDuty duty = dutyRepository
                                .findById(dutyId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Staff duty not found with id: "
                                                                + dutyId));

                facilityAccessService.validateFacilityAccess(
                                duty.getFacility().getId());

                if (duty.getStatus() != DutyStatus.ON_DUTY) {
                        throw new IllegalStateException(
                                        "Only staff currently on duty can check out");
                }

                duty.setCheckOutAt(
                                java.time.LocalDateTime.now());

                duty.setStatus(
                                DutyStatus.COMPLETED);

                StaffDuty saved = dutyRepository.save(duty);

                return mapToResponse(saved);
        }

        // =========================================================
        // GET STAFF DUTY HISTORY
        // =========================================================

        public List<StaffDutyResponse> getStaffDutyHistory(
                        Long staffId) {

                Staff staff = staffRepository
                                .findById(staffId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Staff not found with id: "
                                                                + staffId));

                facilityAccessService.validateFacilityAccess(
                                staff.getFacility().getId());

                return dutyRepository
                                .findByStaffIdOrderByDutyDateDescShiftStartDesc(
                                                staffId)
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =========================================================
        // GET CURRENTLY ON-DUTY STAFF
        // =========================================================

        public List<StaffDutyResponse> getOnDutyStaff(
                        Long facilityId) {

                facilityAccessService.validateFacilityAccess(facilityId);

                return dutyRepository
                                .findByFacilityIdAndStatusOrderByDutyDateAscShiftStartAsc(
                                                facilityId,
                                                DutyStatus.ON_DUTY)
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =========================================================
        // MARK STAFF ABSENT
        // =========================================================

        @Transactional
        public StaffDutyResponse markAbsent(Long dutyId) {

                StaffDuty duty = dutyRepository
                                .findById(dutyId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Staff duty not found with id: "
                                                                + dutyId));

                facilityAccessService.validateFacilityAccess(
                                duty.getFacility().getId());

                if (duty.getStatus() != DutyStatus.SCHEDULED) {
                        throw new IllegalStateException(
                                        "Only scheduled duties can be marked absent");
                }

                duty.setStatus(DutyStatus.ABSENT);

                StaffDuty saved = dutyRepository.save(duty);

                return mapToResponse(saved);
        }

        // =========================================================
        // CANCEL DUTY
        // =========================================================

        @Transactional
        public StaffDutyResponse cancelDuty(Long dutyId) {

                StaffDuty duty = dutyRepository
                                .findById(dutyId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Staff duty not found with id: "
                                                                + dutyId));

                facilityAccessService.validateFacilityAccess(
                                duty.getFacility().getId());

                if (duty.getStatus() != DutyStatus.SCHEDULED) {
                        throw new IllegalStateException(
                                        "Only scheduled duties can be cancelled");
                }

                duty.setStatus(DutyStatus.CANCELLED);

                StaffDuty saved = dutyRepository.save(duty);

                return mapToResponse(saved);
        }

        // =========================================================
        // GET FACILITY DUTY SUMMARY
        // =========================================================

        public StaffDutySummaryResponse getDutySummary(
                        Long facilityId,
                        LocalDate dutyDate) {

                facilityAccessService.validateFacilityAccess(facilityId);

                Facility facility = facilityRepository
                                .findById(facilityId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Facility not found with id: "
                                                                + facilityId));

                StaffDutySummaryResponse response = new StaffDutySummaryResponse();

                response.setFacilityId(facility.getId());
                response.setFacilityName(facility.getFacilityName());
                response.setDutyDate(dutyDate);

                response.setTotalScheduled(
                                dutyRepository.countByFacilityIdAndDutyDateAndStatus(
                                                facilityId,
                                                dutyDate,
                                                DutyStatus.SCHEDULED));

                response.setOnDuty(
                                dutyRepository.countByFacilityIdAndDutyDateAndStatus(
                                                facilityId,
                                                dutyDate,
                                                DutyStatus.ON_DUTY));

                response.setCompleted(
                                dutyRepository.countByFacilityIdAndDutyDateAndStatus(
                                                facilityId,
                                                dutyDate,
                                                DutyStatus.COMPLETED));

                response.setAbsent(
                                dutyRepository.countByFacilityIdAndDutyDateAndStatus(
                                                facilityId,
                                                dutyDate,
                                                DutyStatus.ABSENT));

                response.setCancelled(
                                dutyRepository.countByFacilityIdAndDutyDateAndStatus(
                                                facilityId,
                                                dutyDate,
                                                DutyStatus.CANCELLED));

                // Total duties = all non-cancelled duties
                response.setTotalDuties(
                                response.getTotalScheduled()
                                                + response.getOnDuty()
                                                + response.getCompleted()
                                                + response.getAbsent());

                return response;
        }

        // =========================================================
        // MAP ENTITY -> RESPONSE
        // =========================================================

        private StaffDutyResponse mapToResponse(
                        StaffDuty duty) {

                StaffDutyResponse response = new StaffDutyResponse();

                response.setDutyId(
                                duty.getId());

                response.setStaffId(
                                duty.getStaff().getId());

                response.setEmployeeCode(
                                duty.getStaff().getEmployeeCode());

                response.setStaffName(
                                duty.getStaff().getFullName());

                response.setFacilityId(
                                duty.getFacility().getId());

                response.setFacilityName(
                                duty.getFacility().getFacilityName());

                response.setDutyDate(
                                duty.getDutyDate());

                response.setDutyArea(
                                duty.getDutyArea());

                response.setShiftStart(
                                duty.getShiftStart());

                response.setShiftEnd(
                                duty.getShiftEnd());

                response.setStatus(
                                duty.getStatus());

                response.setCheckInAt(
                                duty.getCheckInAt());

                response.setCheckOutAt(
                                duty.getCheckOutAt());

                response.setRemarks(
                                duty.getRemarks());

                response.setCreatedAt(
                                duty.getCreatedAt());

                response.setUpdatedAt(
                                duty.getUpdatedAt());

                return response;
        }
}