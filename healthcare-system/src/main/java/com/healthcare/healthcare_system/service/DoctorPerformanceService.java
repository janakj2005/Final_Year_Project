package com.healthcare.healthcare_system.service;

import java.time.Duration;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.healthcare.healthcare_system.entity.DoctorPerformance;
import com.healthcare.healthcare_system.entity.PatientVisit;
import com.healthcare.healthcare_system.repository.DoctorPerformanceRepository;

import com.healthcare.healthcare_system.dto.DoctorPerformanceSummaryResponse;
import com.healthcare.healthcare_system.entity.Staff;

import com.healthcare.healthcare_system.repository.FacilityRepository;

import java.util.List;

import com.healthcare.healthcare_system.dto.DoctorPerformanceResponse;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.StaffRepository;

@Service
public class DoctorPerformanceService {

        private final DoctorPerformanceRepository performanceRepository;
        private final StaffRepository staffRepository;

        private final FacilityRepository facilityRepository;

        public DoctorPerformanceService(
                        DoctorPerformanceRepository performanceRepository,
                        StaffRepository staffRepository,
                        FacilityRepository facilityRepository) {

                this.performanceRepository = performanceRepository;

                this.staffRepository = staffRepository;

                this.facilityRepository = facilityRepository;
        }

        // =========================================================
        // CALCULATE AND SAVE DOCTOR PERFORMANCE
        // =========================================================

        @Transactional
        public void recordPerformance(PatientVisit visit) {

                // -----------------------------------------------------
                // 1. PREVENT DUPLICATE PERFORMANCE RECORD
                // -----------------------------------------------------

                if (performanceRepository
                                .existsByVisitId(visit.getId())) {

                        return;
                }

                // -----------------------------------------------------
                // 2. VALIDATE REQUIRED DATA
                // -----------------------------------------------------

                if (visit.getDoctor() == null
                                || visit.getWaitingForDoctorAt() == null
                                || visit.getConsultationStartedAt() == null) {

                        return;
                }

                // -----------------------------------------------------
                // 3. CALCULATE RESPONSE TIME
                // -----------------------------------------------------

                long responseMinutes = Duration.between(
                                visit.getWaitingForDoctorAt(),
                                visit.getConsultationStartedAt()).toMinutes();

                // Safety check
                if (responseMinutes < 0) {
                        responseMinutes = 0;
                }

                // -----------------------------------------------------
                // 4. CALCULATE POINTS
                // -----------------------------------------------------

                int points;
                String reason;

                if (responseMinutes <= 5) {

                        points = 10;
                        reason = "Excellent response: consultation started within 5 minutes";

                } else if (responseMinutes <= 10) {

                        points = 5;
                        reason = "Good response: consultation started within 10 minutes";

                } else if (responseMinutes <= 20) {

                        points = 0;
                        reason = "Average response: consultation started within 20 minutes";

                } else {

                        points = -10;
                        reason = "Delayed response: consultation started after 20 minutes";
                }

                // -----------------------------------------------------
                // 5. CREATE PERFORMANCE RECORD
                // -----------------------------------------------------

                DoctorPerformance performance = new DoctorPerformance();

                performance.setDoctor(
                                visit.getDoctor());

                performance.setVisit(
                                visit);

                performance.setResponseTimeMinutes(
                                responseMinutes);

                performance.setPoints(
                                points);

                performance.setReason(
                                reason);

                // -----------------------------------------------------
                // 6. SAVE
                // -----------------------------------------------------

                performanceRepository.save(
                                performance);
        }

        // =========================================================
        // GET DOCTOR PERFORMANCE HISTORY
        // =========================================================

        public List<DoctorPerformanceResponse> getDoctorPerformance(
                        Long doctorId) {

                if (!staffRepository.existsById(doctorId)) {

                        throw new ResourceNotFoundException(
                                        "Doctor not found with id: " + doctorId);
                }

                return performanceRepository
                                .findByDoctorIdOrderByCreatedAtDesc(doctorId)
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =========================================================
        // GET DOCTOR LEADERBOARD
        // =========================================================

        public List<DoctorPerformanceSummaryResponse> getDoctorLeaderboard() {

                List<Object[]> leaderboard = performanceRepository
                                .findDoctorLeaderboard();

                return leaderboard
                                .stream()
                                .map(row -> {

                                        Long doctorId = ((Number) row[0]).longValue();

                                        return getDoctorPerformanceSummary(
                                                        doctorId);
                                })
                                .toList();
        }

        // =========================================================
        // GET FACILITY-WISE DOCTOR LEADERBOARD
        // =========================================================

        public List<DoctorPerformanceSummaryResponse> getDoctorLeaderboardByFacility(
                        Long facilityId) {

                // Check facility exists
                if (!facilityRepository.existsById(facilityId)) {

                        throw new ResourceNotFoundException(
                                        "Facility not found with id: "
                                                        + facilityId);
                }

                List<Object[]> leaderboard = performanceRepository
                                .findDoctorLeaderboardByFacilityId(
                                                facilityId);

                return leaderboard
                                .stream()
                                .map(row -> {

                                        Long doctorId = ((Number) row[0]).longValue();

                                        return getDoctorPerformanceSummary(
                                                        doctorId);
                                })
                                .toList();
        }

        // =========================================================
        // GET DOCTOR PERFORMANCE SUMMARY
        // =========================================================

        public DoctorPerformanceSummaryResponse getDoctorPerformanceSummary(
                        Long doctorId) {

                // -----------------------------------------------------
                // 1. FIND DOCTOR
                // -----------------------------------------------------

                Staff doctor = staffRepository
                                .findById(doctorId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Doctor not found with id: "
                                                                + doctorId));

                // -----------------------------------------------------
                // 2. GET PERFORMANCE HISTORY
                // -----------------------------------------------------

                List<DoctorPerformance> records = performanceRepository
                                .findByDoctorIdOrderByCreatedAtDesc(
                                                doctorId);

                int rewardedCases = (int) records
                                .stream()
                                .filter(record -> record.getPoints() > 0)
                                .count();

                int penaltyCases = (int) records
                                .stream()
                                .filter(record -> record.getPoints() < 0)
                                .count();

                int neutralCases = (int) records
                                .stream()
                                .filter(record -> record.getPoints() == 0)
                                .count();

                double averageResponseTime = records
                                .stream()
                                .mapToLong(
                                                DoctorPerformance::getResponseTimeMinutes)
                                .average()
                                .orElse(0.0);

                String performanceRating;

                if (records.isEmpty()) {

                        performanceRating = "NOT_RATED";

                } else if (averageResponseTime <= 5) {

                        performanceRating = "EXCELLENT";

                } else if (averageResponseTime <= 10) {

                        performanceRating = "GOOD";

                } else if (averageResponseTime <= 20) {

                        performanceRating = "AVERAGE";

                } else {

                        performanceRating = "POOR";
                }

                // -----------------------------------------------------
                // 3. GET TOTAL POINTS
                // -----------------------------------------------------

                Integer totalPoints = performanceRepository
                                .getTotalPointsByDoctorId(
                                                doctorId);

                // -----------------------------------------------------
                // 4. BUILD SUMMARY
                // -----------------------------------------------------

                DoctorPerformanceSummaryResponse response = new DoctorPerformanceSummaryResponse();

                response.setDoctorId(
                                doctor.getId());

                response.setDoctorName(
                                doctor.getFullName());

                response.setTotalPoints(
                                totalPoints);

                response.setTotalCases(
                                records.size());

                response.setAverageResponseTimeMinutes(
                                averageResponseTime);

                response.setPerformanceRating(
                                performanceRating);

                response.setRewardedCases(rewardedCases);
                response.setPenaltyCases(penaltyCases);
                response.setNeutralCases(neutralCases);

                return response;
        }

        // =========================================================
        // MAP ENTITY TO RESPONSE
        // =========================================================

        private DoctorPerformanceResponse mapToResponse(
                        DoctorPerformance performance) {

                DoctorPerformanceResponse response = new DoctorPerformanceResponse();

                response.setId(
                                performance.getId());

                response.setDoctorId(
                                performance.getDoctor().getId());

                response.setDoctorName(
                                performance.getDoctor().getFullName());

                response.setVisitId(
                                performance.getVisit().getId());

                response.setVisitNumber(
                                performance.getVisit().getVisitNumber());

                response.setResponseTimeMinutes(
                                performance.getResponseTimeMinutes());

                response.setPoints(
                                performance.getPoints());

                response.setReason(
                                performance.getReason());

                response.setCreatedAt(
                                performance.getCreatedAt());

                return response;
        }
}