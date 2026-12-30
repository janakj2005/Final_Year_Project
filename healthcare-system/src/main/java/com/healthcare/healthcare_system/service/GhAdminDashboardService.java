package com.healthcare.healthcare_system.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import com.healthcare.healthcare_system.dto.WaitingPatientResponse;
import com.healthcare.healthcare_system.dto.ConsultationPatientResponse;
import com.healthcare.healthcare_system.dto.GhAdminDashboardResponse;
import com.healthcare.healthcare_system.entity.Facility;
import com.healthcare.healthcare_system.entity.ReferralStatus;
import com.healthcare.healthcare_system.entity.Specialization;
import com.healthcare.healthcare_system.entity.VisitStatus;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.DoctorPerformanceRepository;
import com.healthcare.healthcare_system.repository.FacilityRepository;
import com.healthcare.healthcare_system.repository.PatientVisitRepository;
import com.healthcare.healthcare_system.repository.ReferralRepository;
import com.healthcare.healthcare_system.repository.StaffRepository;
import com.healthcare.healthcare_system.dto.DailyVisitTrendResponse;
import java.util.ArrayList;
import com.healthcare.healthcare_system.dto.DailyTreatmentTrendResponse;
import com.healthcare.healthcare_system.dto.DailyReferralTrendResponse;
import com.healthcare.healthcare_system.dto.DoctorPerformanceSummaryResponse;
import com.healthcare.healthcare_system.dto.RecentTreatmentResponse;
import com.healthcare.healthcare_system.dto.ActiveCriticalPatientResponse;
import com.healthcare.healthcare_system.entity.PatientVisit;

@Service
public class GhAdminDashboardService {

        private final FacilityRepository facilityRepository;
        private final StaffRepository staffRepository;
        private final PatientVisitRepository visitRepository;
        private final ReferralRepository referralRepository;
        private final DoctorPerformanceRepository performanceRepository;

        // =========================================================
        // CONSTRUCTOR
        // =========================================================

        public GhAdminDashboardService(
                        FacilityRepository facilityRepository,
                        StaffRepository staffRepository,
                        PatientVisitRepository visitRepository,
                        ReferralRepository referralRepository,
                        DoctorPerformanceRepository performanceRepository) {

                this.facilityRepository = facilityRepository;
                this.staffRepository = staffRepository;
                this.visitRepository = visitRepository;
                this.referralRepository = referralRepository;
                this.performanceRepository = performanceRepository;
        }

        // =========================================================
        // GET GH ADMIN DASHBOARD
        // =========================================================

        public GhAdminDashboardResponse getDashboard(
                        Long facilityId) {

                // =====================================================
                // 1. FIND FACILITY
                // =====================================================

                Facility facility = facilityRepository
                                .findById(facilityId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Facility not found with id: "
                                                                + facilityId));

                // =====================================================
                // 2. TOTAL DOCTORS
                // =====================================================

                long totalDoctors = staffRepository
                                .countByFacilityIdAndSpecializationNot(
                                                facilityId,
                                                Specialization.NONE);

                // =====================================================
                // 3. TOTAL DISTINCT PATIENTS
                // =====================================================

                long totalPatients = visitRepository
                                .countDistinctPatientsByFacilityId(
                                                facilityId);

                // =====================================================
                // 4. WAITING PATIENTS
                // =====================================================

                long waitingPatients = visitRepository
                                .countByFacilityIdAndStatus(
                                                facilityId,
                                                VisitStatus.WAITING_FOR_DOCTOR);

                // =====================================================
                // 5. PATIENTS IN CONSULTATION
                // =====================================================

                long patientsInConsultation = visitRepository
                                .countByFacilityIdAndStatus(
                                                facilityId,
                                                VisitStatus.IN_CONSULTATION);

                // =====================================================
                // 6. COMPLETED TREATMENTS
                // =====================================================

                long completedTreatments = visitRepository
                                .countByFacilityIdAndStatus(
                                                facilityId,
                                                VisitStatus.TREATMENT_COMPLETED);

                // =====================================================
                // 7. PENDING REFERRALS
                // =====================================================

                long pendingReferrals = referralRepository
                                .countByDestinationFacilityIdAndStatus(
                                                facilityId,
                                                ReferralStatus.PENDING);

                // =====================================================
                // 8. ACTIVE REFERRALS
                // =====================================================

                long activeReferrals = referralRepository
                                .countByDestinationFacilityIdAndStatusIn(
                                                facilityId,
                                                List.of(
                                                                ReferralStatus.PENDING,
                                                                ReferralStatus.ACCEPTED,
                                                                ReferralStatus.IN_TRANSIT,
                                                                ReferralStatus.ARRIVED));

                // =====================================================
                // 9. COMPLETED REFERRALS
                // =====================================================

                long completedReferrals = referralRepository
                                .countByDestinationFacilityIdAndStatus(
                                                facilityId,
                                                ReferralStatus.COMPLETED);

                // =====================================================
                // 10. REJECTED REFERRALS
                // =====================================================

                long rejectedReferrals = referralRepository
                                .countByDestinationFacilityIdAndStatus(
                                                facilityId,
                                                ReferralStatus.REJECTED);

                // =====================================================
                // 11. CANCELLED REFERRALS
                // =====================================================

                long cancelledReferrals = referralRepository
                                .countByDestinationFacilityIdAndStatus(
                                                facilityId,
                                                ReferralStatus.CANCELLED);

                // =====================================================
                // 12. TOTAL DOCTOR PERFORMANCE CASES
                // =====================================================

                long totalPerformanceCases = performanceRepository
                                .countByDoctorFacilityId(
                                                facilityId);

                // =====================================================
                // 13. REWARDED CASES
                // =====================================================

                long totalRewardedCases = performanceRepository
                                .countByDoctorFacilityIdAndPointsGreaterThan(
                                                facilityId,
                                                0);

                // =====================================================
                // 14. NEUTRAL CASES
                // =====================================================

                long totalNeutralCases = performanceRepository
                                .countByDoctorFacilityIdAndPoints(
                                                facilityId,
                                                0);

                // =====================================================
                // 15. PENALTY CASES
                // =====================================================

                long totalPenaltyCases = performanceRepository
                                .countByDoctorFacilityIdAndPointsLessThan(
                                                facilityId,
                                                0);

                // =====================================================
                // 16. AVERAGE DOCTOR RESPONSE TIME
                // =====================================================

                Double averageDoctorResponseTime = performanceRepository
                                .getAverageResponseTimeByFacilityId(
                                                facilityId);

                // =====================================================
                // 17. ML RISK COUNTS
                // =====================================================

                long criticalRiskPatients = visitRepository
                                .countByFacilityIdAndPredictedRiskLevel(
                                                facilityId,
                                                "CRITICAL");

                long highRiskPatients = visitRepository
                                .countByFacilityIdAndPredictedRiskLevel(
                                                facilityId,
                                                "HIGH");

                long moderateRiskPatients = visitRepository
                                .countByFacilityIdAndPredictedRiskLevel(
                                                facilityId,
                                                "MODERATE");

                long lowRiskPatients = visitRepository
                                .countByFacilityIdAndPredictedRiskLevel(
                                                facilityId,
                                                "LOW");

                // =====================================================
                // 18. TOTAL VISITS
                // =====================================================

                long totalVisits = visitRepository
                                .countByFacilityId(
                                                facilityId);

                // =====================================================
                // 19. TODAY DATE RANGE
                // =====================================================

                LocalDateTime startOfDay = LocalDate.now()
                                .atStartOfDay();

                LocalDateTime startOfNextDay = LocalDate.now()
                                .plusDays(1)
                                .atStartOfDay();

                // =========================================================
                // TODAY'S INCOMING REFERRALS
                // =========================================================

                long todayIncomingReferrals = referralRepository
                                .countTodayIncomingReferrals(
                                                facilityId,
                                                startOfDay,
                                                startOfNextDay);

                // =====================================================
                // 20. TODAY'S VISITS
                // =====================================================

                long todayVisits = visitRepository
                                .countTodayVisitsByFacility(
                                                facilityId,
                                                startOfDay,
                                                startOfNextDay);

                // =====================================================
                // 21. TODAY'S COMPLETED TREATMENTS
                // =====================================================

                long todayCompletedTreatments = visitRepository
                                .countTodayCompletedTreatments(
                                                facilityId,
                                                VisitStatus.TREATMENT_COMPLETED,
                                                startOfDay,
                                                startOfNextDay);

                long activeCriticalPatients = visitRepository
                                .countActiveCriticalPatientsByFacilityId(
                                                facilityId);

                // =====================================================
                // 22. BUILD RESPONSE
                // =====================================================

                GhAdminDashboardResponse response = new GhAdminDashboardResponse();

                response.setFacilityId(
                                facility.getId());

                response.setFacilityName(
                                facility.getFacilityName());

                response.setTotalDoctors(
                                totalDoctors);

                response.setTotalPatients(
                                totalPatients);

                response.setTotalVisits(
                                totalVisits);

                response.setTodayVisits(
                                todayVisits);

                response.setWaitingPatients(
                                waitingPatients);

                response.setPatientsInConsultation(
                                patientsInConsultation);

                response.setCompletedTreatments(
                                completedTreatments);

                response.setTodayCompletedTreatments(
                                todayCompletedTreatments);

                // =====================================================
                // REFERRALS
                // =====================================================

                response.setPendingReferrals(
                                pendingReferrals);

                response.setActiveReferrals(
                                activeReferrals);

                response.setCompletedReferrals(
                                completedReferrals);

                response.setRejectedReferrals(
                                rejectedReferrals);

                response.setCancelledReferrals(
                                cancelledReferrals);

                // =====================================================
                // DOCTOR PERFORMANCE
                // =====================================================

                response.setTotalPerformanceCases(
                                totalPerformanceCases);

                response.setTotalRewardedCases(
                                totalRewardedCases);

                response.setTotalNeutralCases(
                                totalNeutralCases);

                response.setTotalPenaltyCases(
                                totalPenaltyCases);

                response.setAverageDoctorResponseTime(
                                averageDoctorResponseTime);

                // =====================================================
                // ML RISK DISTRIBUTION
                // =====================================================

                response.setCriticalRiskPatients(
                                criticalRiskPatients);

                response.setHighRiskPatients(
                                highRiskPatients);

                response.setModerateRiskPatients(
                                moderateRiskPatients);

                response.setLowRiskPatients(
                                lowRiskPatients);

                response.setTodayIncomingReferrals(
                                todayIncomingReferrals);

                response.setActiveCriticalPatients(
                                activeCriticalPatients);

                return response;
        }

        // =========================================================
        // GET LAST 7 DAYS VISIT TREND
        // =========================================================

        public List<DailyVisitTrendResponse> getSevenDayVisitTrend(
                        Long facilityId) {

                // Check facility exists
                if (!facilityRepository.existsById(facilityId)) {

                        throw new ResourceNotFoundException(
                                        "Facility not found with id: "
                                                        + facilityId);
                }

                List<DailyVisitTrendResponse> trend = new ArrayList<>();

                LocalDate today = LocalDate.now();

                // Start from 6 days ago and finish with today
                for (int i = 6; i >= 0; i--) {

                        LocalDate date = today.minusDays(i);

                        LocalDateTime startTime = date.atStartOfDay();

                        LocalDateTime endTime = date.plusDays(1)
                                        .atStartOfDay();

                        long visitCount = visitRepository
                                        .countVisitsByFacilityAndDateRange(
                                                        facilityId,
                                                        startTime,
                                                        endTime);

                        trend.add(
                                        new DailyVisitTrendResponse(
                                                        date,
                                                        visitCount));
                }

                return trend;
        }

        // =========================================================
        // GET LAST 7 DAYS COMPLETED TREATMENT TREND
        // =========================================================

        public List<DailyTreatmentTrendResponse> getSevenDayTreatmentTrend(
                        Long facilityId) {

                // Check facility exists
                if (!facilityRepository.existsById(facilityId)) {

                        throw new ResourceNotFoundException(
                                        "Facility not found with id: "
                                                        + facilityId);
                }

                List<DailyTreatmentTrendResponse> trend = new ArrayList<>();

                LocalDate today = LocalDate.now();

                // Start from 6 days ago and finish with today
                for (int i = 6; i >= 0; i--) {

                        LocalDate date = today.minusDays(i);

                        LocalDateTime startTime = date.atStartOfDay();

                        LocalDateTime endTime = date.plusDays(1)
                                        .atStartOfDay();

                        long completedCount = visitRepository
                                        .countCompletedTreatmentsByFacilityAndDateRange(
                                                        facilityId,
                                                        VisitStatus.TREATMENT_COMPLETED,
                                                        startTime,
                                                        endTime);

                        trend.add(
                                        new DailyTreatmentTrendResponse(
                                                        date,
                                                        completedCount));
                }

                return trend;
        }

        // =========================================================
        // GET LAST 7 DAYS INCOMING REFERRAL TREND
        // =========================================================

        public List<DailyReferralTrendResponse> getSevenDayReferralTrend(
                        Long facilityId) {

                // Check facility exists
                if (!facilityRepository.existsById(facilityId)) {

                        throw new ResourceNotFoundException(
                                        "Facility not found with id: "
                                                        + facilityId);
                }

                List<DailyReferralTrendResponse> trend = new ArrayList<>();

                LocalDate today = LocalDate.now();

                // Start from 6 days ago and finish with today
                for (int i = 6; i >= 0; i--) {

                        LocalDate date = today.minusDays(i);

                        LocalDateTime startTime = date.atStartOfDay();

                        LocalDateTime endTime = date.plusDays(1)
                                        .atStartOfDay();

                        long referralCount = referralRepository
                                        .countIncomingReferralsByFacilityAndDateRange(
                                                        facilityId,
                                                        startTime,
                                                        endTime);

                        trend.add(
                                        new DailyReferralTrendResponse(
                                                        date,
                                                        referralCount));
                }

                return trend;
        }

        // =========================================================
        // GET DOCTOR PERFORMANCE SUMMARY BY FACILITY
        // =========================================================

        public List<DoctorPerformanceSummaryResponse> getDoctorPerformanceSummary(
                        Long facilityId) {

                // Check facility exists
                if (!facilityRepository.existsById(facilityId)) {

                        throw new ResourceNotFoundException(
                                        "Facility not found with id: "
                                                        + facilityId);
                }

                // Get doctors ordered by total points
                List<Object[]> leaderboard = performanceRepository
                                .findDoctorLeaderboardByFacilityId(
                                                facilityId);

                List<DoctorPerformanceSummaryResponse> result = new ArrayList<>();

                for (Object[] row : leaderboard) {

                        Long doctorId = ((Number) row[0]).longValue();

                        Integer totalPoints = row[1] == null
                                        ? 0
                                        : ((Number) row[1]).intValue();

                        // Find doctor
                        var doctor = staffRepository
                                        .findById(doctorId)
                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                        "Doctor not found with id: "
                                                                        + doctorId));

                        // Total cases
                        int totalCases = (int) performanceRepository
                                        .countByDoctorId(
                                                        doctorId);

                        // Rewarded cases
                        int rewardedCases = (int) performanceRepository
                                        .countByDoctorIdAndPointsGreaterThan(
                                                        doctorId,
                                                        0);

                        // Penalty cases
                        int penaltyCases = (int) performanceRepository
                                        .countByDoctorIdAndPointsLessThan(
                                                        doctorId,
                                                        0);

                        // Neutral cases
                        int neutralCases = (int) performanceRepository
                                        .countByDoctorIdAndPoints(
                                                        doctorId,
                                                        0);

                        // Average response time
                        Double averageResponseTime = performanceRepository
                                        .getAverageResponseTimeByDoctorId(
                                                        doctorId);

                        // =================================================
                        // PERFORMANCE RATING
                        // =================================================

                        String performanceRating;

                        if (totalPoints >= 50) {

                                performanceRating = "EXCELLENT";

                        } else if (totalPoints >= 20) {

                                performanceRating = "GOOD";

                        } else if (totalPoints >= 0) {

                                performanceRating = "AVERAGE";

                        } else {

                                performanceRating = "NEEDS_IMPROVEMENT";
                        }

                        // =================================================
                        // BUILD DTO
                        // =================================================

                        DoctorPerformanceSummaryResponse response = new DoctorPerformanceSummaryResponse();

                        response.setDoctorId(
                                        doctorId);

                        response.setDoctorName(
                                        doctor.getFullName());

                        response.setTotalPoints(
                                        totalPoints);

                        response.setTotalCases(
                                        totalCases);

                        response.setRewardedCases(
                                        rewardedCases);

                        response.setPenaltyCases(
                                        penaltyCases);

                        response.setNeutralCases(
                                        neutralCases);

                        response.setAverageResponseTimeMinutes(
                                        averageResponseTime);

                        response.setPerformanceRating(
                                        performanceRating);

                        result.add(response);
                }

                return result;
        }

        // =========================================================
        // ACTIVE CRITICAL PATIENTS
        // =========================================================

        public List<ActiveCriticalPatientResponse> getActiveCriticalPatients(Long facilityId) {

                List<PatientVisit> visits = visitRepository
                                .findActiveCriticalPatientsByFacilityId(
                                                facilityId);

                return visits.stream()
                                .map(visit -> {

                                        ActiveCriticalPatientResponse response = new ActiveCriticalPatientResponse();

                                        response.setVisitId(
                                                        visit.getId());

                                        response.setVisitNumber(
                                                        visit.getVisitNumber());

                                        response.setPatientId(
                                                        visit.getPatient().getId());

                                        response.setPatientNumber(
                                                        visit.getPatient()
                                                                        .getPatientNumber());

                                        response.setPatientName(
                                                        visit.getPatient()
                                                                        .getFullName());

                                        response.setRiskLevel(
                                                        visit.getPredictedRiskLevel());

                                        response.setRiskConfidence(
                                                        visit.getRiskConfidence());

                                        response.setStatus(
                                                        visit.getStatus());

                                        response.setVisitTime(
                                                        visit.getVisitTime());

                                        response.setWaitingForDoctorAt(
                                                        visit.getWaitingForDoctorAt());

                                        return response;
                                })
                                .toList();
        }

        // =========================================================
        // WAITING PATIENTS
        // =========================================================

        public List<WaitingPatientResponse> getWaitingPatients(Long facilityId) {

                List<PatientVisit> visits = visitRepository
                                .findByFacilityIdAndStatusOrderByWaitingForDoctorAtAsc(
                                                facilityId,
                                                VisitStatus.WAITING_FOR_DOCTOR);

                return visits.stream()
                                .map(visit -> {

                                        WaitingPatientResponse response = new WaitingPatientResponse();

                                        response.setVisitId(
                                                        visit.getId());

                                        response.setVisitNumber(
                                                        visit.getVisitNumber());

                                        response.setPatientId(
                                                        visit.getPatient().getId());

                                        response.setPatientNumber(
                                                        visit.getPatient()
                                                                        .getPatientNumber());

                                        response.setPatientName(
                                                        visit.getPatient()
                                                                        .getFullName());

                                        response.setRiskLevel(
                                                        visit.getPredictedRiskLevel());

                                        response.setRiskConfidence(
                                                        visit.getRiskConfidence());

                                        response.setVisitTime(
                                                        visit.getVisitTime());

                                        response.setWaitingForDoctorAt(
                                                        visit.getWaitingForDoctorAt());

                                        return response;
                                })
                                .toList();
        }

        // =========================================================
        // PATIENTS CURRENTLY IN CONSULTATION
        // =========================================================

        public List<ConsultationPatientResponse> getPatientsInConsultation(Long facilityId) {

                List<PatientVisit> visits = visitRepository
                                .findByFacilityIdAndStatusOrderByConsultationStartedAtAsc(
                                                facilityId,
                                                VisitStatus.IN_CONSULTATION);

                return visits.stream()
                                .map(visit -> {

                                        ConsultationPatientResponse response = new ConsultationPatientResponse();

                                        response.setVisitId(
                                                        visit.getId());

                                        response.setVisitNumber(
                                                        visit.getVisitNumber());

                                        response.setPatientId(
                                                        visit.getPatient().getId());

                                        response.setPatientNumber(
                                                        visit.getPatient()
                                                                        .getPatientNumber());

                                        response.setPatientName(
                                                        visit.getPatient()
                                                                        .getFullName());

                                        response.setRiskLevel(
                                                        visit.getPredictedRiskLevel());

                                        response.setRiskConfidence(
                                                        visit.getRiskConfidence());

                                        // Doctor should normally exist once
                                        // consultation has started.
                                        if (visit.getDoctor() != null) {

                                                response.setDoctorId(
                                                                visit.getDoctor().getId());

                                                response.setDoctorName(
                                                                visit.getDoctor()
                                                                                .getFullName());
                                        }

                                        response.setVisitTime(
                                                        visit.getVisitTime());

                                        response.setConsultationStartedAt(
                                                        visit.getConsultationStartedAt());

                                        return response;
                                })
                                .toList();
        }

        // =========================================================
        // RECENT COMPLETED TREATMENTS
        // =========================================================

        public List<RecentTreatmentResponse> getRecentCompletedTreatments(Long facilityId) {

                List<PatientVisit> visits = visitRepository
                                .findTop10ByFacilityIdAndStatusOrderByTreatmentCompletedAtDesc(
                                                facilityId,
                                                VisitStatus.TREATMENT_COMPLETED);

                return visits.stream()
                                .map(visit -> {

                                        RecentTreatmentResponse response = new RecentTreatmentResponse();

                                        response.setVisitId(
                                                        visit.getId());

                                        response.setVisitNumber(
                                                        visit.getVisitNumber());

                                        response.setPatientId(
                                                        visit.getPatient().getId());

                                        response.setPatientNumber(
                                                        visit.getPatient()
                                                                        .getPatientNumber());

                                        response.setPatientName(
                                                        visit.getPatient()
                                                                        .getFullName());

                                        if (visit.getDoctor() != null) {

                                                response.setDoctorId(
                                                                visit.getDoctor().getId());

                                                response.setDoctorName(
                                                                visit.getDoctor()
                                                                                .getFullName());
                                        }

                                        response.setRiskLevel(
                                                        visit.getPredictedRiskLevel());

                                        response.setFinalDiagnosis(
                                                        visit.getFinalDiagnosis());

                                        response.setTreatmentCompletedAt(
                                                        visit.getTreatmentCompletedAt());

                                        return response;
                                })
                                .toList();
        }
}