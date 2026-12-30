package com.healthcare.healthcare_system.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.healthcare.healthcare_system.dto.StaffRequest;
import com.healthcare.healthcare_system.entity.Facility;
import com.healthcare.healthcare_system.entity.Staff;
import com.healthcare.healthcare_system.exception.DuplicateResourceException;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.FacilityRepository;
import com.healthcare.healthcare_system.repository.StaffRepository;
import com.healthcare.healthcare_system.dto.StaffMonitoringResponse;
import com.healthcare.healthcare_system.entity.StaffStatus;
import com.healthcare.healthcare_system.entity.DutyStatus;
import com.healthcare.healthcare_system.repository.StaffDutyRepository;

@Service
public class StaffService {

        private final StaffRepository staffRepository;
        private final FacilityRepository facilityRepository;
        private final StaffDutyRepository staffDutyRepository;

        public StaffService(
                        StaffRepository staffRepository,
                        FacilityRepository facilityRepository,
                        StaffDutyRepository staffDutyRepository) {

                this.staffRepository = staffRepository;
                this.facilityRepository = facilityRepository;
                this.staffDutyRepository = staffDutyRepository;
        }

        public Staff createStaff(StaffRequest request) {

                if (staffRepository.existsByEmployeeCode(request.getEmployeeCode())) {
                        throw new DuplicateResourceException(
                                        "Employee code already exists: " + request.getEmployeeCode());
                }

                if (request.getEmail() != null
                                && staffRepository.existsByEmail(request.getEmail())) {

                        throw new DuplicateResourceException(
                                        "Email already exists: " + request.getEmail());
                }

                Facility facility = facilityRepository
                                .findById(request.getFacilityId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Facility not found with id: "
                                                                + request.getFacilityId()));

                Staff staff = new Staff();

                staff.setEmployeeCode(request.getEmployeeCode());
                staff.setFullName(request.getFullName());
                staff.setEmail(request.getEmail());
                staff.setPhone(request.getPhone());
                staff.setDepartment(request.getDepartment());
                staff.setSpecialization(request.getSpecialization());
                staff.setStatus(request.getStatus());

                staff.setFacility(facility);

                return staffRepository.save(staff);
        }

        public List<Staff> getAllStaff() {
                return staffRepository.findAll();
        }

        public Staff getStaffById(Long id) {

                return staffRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Staff not found with id: " + id));
        }

        public StaffMonitoringResponse getStaffMonitoring(
                        Long facilityId) {

                Facility facility = facilityRepository
                                .findById(facilityId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Facility not found with id: "
                                                                + facilityId));

                StaffMonitoringResponse response = new StaffMonitoringResponse();

                response.setFacilityId(
                                facility.getId());

                response.setFacilityName(
                                facility.getFacilityName());

                response.setTotalStaff(
                                staffRepository.countByFacilityId(
                                                facilityId));

                response.setActiveStaff(
                                staffRepository.countByFacilityIdAndStatus(
                                                facilityId,
                                                StaffStatus.ACTIVE));

                response.setInactiveStaff(
                                staffRepository.countByFacilityIdAndStatus(
                                                facilityId,
                                                StaffStatus.INACTIVE));

                response.setOnLeaveStaff(
                                staffRepository.countByFacilityIdAndStatus(
                                                facilityId,
                                                StaffStatus.ON_LEAVE));

                response.setSuspendedStaff(
                                staffRepository.countByFacilityIdAndStatus(
                                                facilityId,
                                                StaffStatus.SUSPENDED));

                response.setOnDutyStaff(
                                staffDutyRepository.countByFacilityIdAndStatus(
                                                facilityId,
                                                DutyStatus.ON_DUTY));

                return response;
        }
}