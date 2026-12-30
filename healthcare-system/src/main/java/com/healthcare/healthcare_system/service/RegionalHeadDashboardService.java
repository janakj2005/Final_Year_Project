package com.healthcare.healthcare_system.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.healthcare.healthcare_system.dto.FacilityMonitoringResponse;
import com.healthcare.healthcare_system.dto.RegionalHeadDashboardResponse;
import com.healthcare.healthcare_system.entity.Facility;
import com.healthcare.healthcare_system.entity.FacilityStatus;
import com.healthcare.healthcare_system.entity.ReferralStatus;
import com.healthcare.healthcare_system.entity.Role;
import com.healthcare.healthcare_system.entity.Specialization;
import com.healthcare.healthcare_system.entity.User;
import com.healthcare.healthcare_system.entity.VisitStatus;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.DoctorPerformanceRepository;
import com.healthcare.healthcare_system.repository.FacilityRepository;
import com.healthcare.healthcare_system.repository.PatientVisitRepository;
import com.healthcare.healthcare_system.repository.ReferralRepository;
import com.healthcare.healthcare_system.repository.StaffRepository;
import com.healthcare.healthcare_system.repository.UserRepository;
import com.healthcare.healthcare_system.dto.DoctorPerformanceSummaryResponse;

@Service
public class RegionalHeadDashboardService {

    private final FacilityRepository facilityRepository;
    private final StaffRepository staffRepository;
    private final PatientVisitRepository visitRepository;
    private final ReferralRepository referralRepository;
    private final DoctorPerformanceRepository performanceRepository;
    private final UserRepository userRepository;
    private final FacilityMonitoringService facilityMonitoringService;

    public RegionalHeadDashboardService(
            FacilityRepository facilityRepository,
            StaffRepository staffRepository,
            PatientVisitRepository visitRepository,
            ReferralRepository referralRepository,
            DoctorPerformanceRepository performanceRepository,
            UserRepository userRepository,
            FacilityMonitoringService facilityMonitoringService) {

        this.facilityRepository = facilityRepository;
        this.staffRepository = staffRepository;
        this.visitRepository = visitRepository;
        this.referralRepository = referralRepository;
        this.performanceRepository = performanceRepository;
        this.userRepository = userRepository;
        this.facilityMonitoringService = facilityMonitoringService;
    }

    // =========================================================
    // GET REGIONAL HEAD DASHBOARD
    // =========================================================

    public RegionalHeadDashboardResponse getDashboard() {

        // -----------------------------------------------------
        // 1. GET LOGGED-IN USER
        // -----------------------------------------------------

        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User currentUser = userRepository
                .findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Logged-in user not found"));

        // -----------------------------------------------------
        // 2. ROLE CHECK
        // -----------------------------------------------------

        if (currentUser.getRole() != Role.REGIONAL_HEAD) {
            throw new IllegalStateException(
                    "Only REGIONAL_HEAD can access "
                            + "the regional dashboard");
        }

        // -----------------------------------------------------
        // 3. STAFF / FACILITY CHECK
        // -----------------------------------------------------

        if (currentUser.getStaff() == null
                || currentUser.getStaff().getFacility() == null) {

            throw new IllegalStateException(
                    "Regional head is not linked "
                            + "to a valid facility");
        }

        String district = currentUser
                .getStaff()
                .getFacility()
                .getDistrict();

        if (district == null
                || district.isBlank()) {

            throw new IllegalStateException(
                    "Regional head does not have "
                            + "a valid district assignment");
        }

        // -----------------------------------------------------
        // 4. GET ACTIVE FACILITIES IN DISTRICT
        // -----------------------------------------------------

        List<Facility> facilities = facilityRepository
                .findByDistrictIgnoreCaseAndStatus(
                        district,
                        FacilityStatus.ACTIVE);

        // -----------------------------------------------------
        // 5. INITIALIZE AGGREGATES
        // -----------------------------------------------------

        long totalDoctors = 0;

        long totalVisits = 0;
        long todayVisits = 0;

        long waitingPatients = 0;
        long patientsInConsultation = 0;

        long completedTreatments = 0;
        long todayCompletedTreatments = 0;

        long pendingReferrals = 0;
        long activeReferrals = 0;
        long completedReferrals = 0;
        long rejectedReferrals = 0;
        long cancelledReferrals = 0;
        long todayIncomingReferrals = 0;

        long criticalRiskPatients = 0;
        long highRiskPatients = 0;
        long moderateRiskPatients = 0;
        long lowRiskPatients = 0;

        long activeCriticalPatients = 0;

        long totalPerformanceCases = 0;
        long totalRewardedCases = 0;
        long totalNeutralCases = 0;
        long totalPenaltyCases = 0;

        // -----------------------------------------------------
        // 6. TODAY RANGE
        // -----------------------------------------------------

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();

        LocalDateTime startOfNextDay = LocalDate.now()
                .plusDays(1)
                .atStartOfDay();

        // -----------------------------------------------------
        // 7. AGGREGATE EACH FACILITY
        // -----------------------------------------------------

        for (Facility facility : facilities) {

            Long facilityId = facility.getId();

            totalDoctors += staffRepository
                    .countByFacilityIdAndSpecializationNot(
                            facilityId,
                            Specialization.NONE);

            totalVisits += visitRepository
                    .countByFacilityId(
                            facilityId);

            todayVisits += visitRepository
                    .countTodayVisitsByFacility(
                            facilityId,
                            startOfDay,
                            startOfNextDay);

            waitingPatients += visitRepository
                    .countByFacilityIdAndStatus(
                            facilityId,
                            VisitStatus.WAITING_FOR_DOCTOR);

            patientsInConsultation += visitRepository
                    .countByFacilityIdAndStatus(
                            facilityId,
                            VisitStatus.IN_CONSULTATION);

            completedTreatments += visitRepository
                    .countByFacilityIdAndStatus(
                            facilityId,
                            VisitStatus.TREATMENT_COMPLETED);

            todayCompletedTreatments += visitRepository
                    .countTodayCompletedTreatments(
                            facilityId,
                            VisitStatus.TREATMENT_COMPLETED,
                            startOfDay,
                            startOfNextDay);

            // -------------------------------------------------
            // REFERRALS
            // -------------------------------------------------

            pendingReferrals += referralRepository
                    .countByDestinationFacilityIdAndStatus(
                            facilityId,
                            ReferralStatus.PENDING);

            activeReferrals += referralRepository
                    .countByDestinationFacilityIdAndStatusIn(
                            facilityId,
                            List.of(
                                    ReferralStatus.PENDING,
                                    ReferralStatus.ACCEPTED,
                                    ReferralStatus.IN_TRANSIT,
                                    ReferralStatus.ARRIVED));

            completedReferrals += referralRepository
                    .countByDestinationFacilityIdAndStatus(
                            facilityId,
                            ReferralStatus.COMPLETED);

            rejectedReferrals += referralRepository
                    .countByDestinationFacilityIdAndStatus(
                            facilityId,
                            ReferralStatus.REJECTED);

            cancelledReferrals += referralRepository
                    .countByDestinationFacilityIdAndStatus(
                            facilityId,
                            ReferralStatus.CANCELLED);

            todayIncomingReferrals += referralRepository
                    .countTodayIncomingReferrals(
                            facilityId,
                            startOfDay,
                            startOfNextDay);

            // -------------------------------------------------
            // ML RISK
            // -------------------------------------------------

            criticalRiskPatients += visitRepository
                    .countByFacilityIdAndPredictedRiskLevel(
                            facilityId,
                            "CRITICAL");

            highRiskPatients += visitRepository
                    .countByFacilityIdAndPredictedRiskLevel(
                            facilityId,
                            "HIGH");

            moderateRiskPatients += visitRepository
                    .countByFacilityIdAndPredictedRiskLevel(
                            facilityId,
                            "MODERATE");

            lowRiskPatients += visitRepository
                    .countByFacilityIdAndPredictedRiskLevel(
                            facilityId,
                            "LOW");

            activeCriticalPatients += visitRepository
                    .countActiveCriticalPatientsByFacilityId(
                            facilityId);

            // -------------------------------------------------
            // DOCTOR PERFORMANCE
            // -------------------------------------------------

            totalPerformanceCases += performanceRepository
                    .countByDoctorFacilityId(
                            facilityId);

            totalRewardedCases += performanceRepository
                    .countByDoctorFacilityIdAndPointsGreaterThan(
                            facilityId,
                            0);

            totalNeutralCases += performanceRepository
                    .countByDoctorFacilityIdAndPoints(
                            facilityId,
                            0);

            totalPenaltyCases += performanceRepository
                    .countByDoctorFacilityIdAndPointsLessThan(
                            facilityId,
                            0);
        }

        // -----------------------------------------------------
        // 8. DISTINCT PATIENTS FOR ENTIRE DISTRICT
        // -----------------------------------------------------

        long totalPatients = visitRepository
                .countDistinctPatientsByDistrict(
                        district);

        // -----------------------------------------------------
        // 9. CORRECT REGIONAL RESPONSE-TIME AVERAGE
        // -----------------------------------------------------

        Double averageDoctorResponseTime = performanceRepository
                .getAverageResponseTimeByDistrict(
                        district);

        // -----------------------------------------------------
        // 10. BUILD RESPONSE
        // -----------------------------------------------------

        RegionalHeadDashboardResponse response = new RegionalHeadDashboardResponse();

        response.setDistrict(district);

        response.setTotalFacilities(
                facilities.size());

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

        response.setTodayIncomingReferrals(
                todayIncomingReferrals);

        response.setCriticalRiskPatients(
                criticalRiskPatients);

        response.setHighRiskPatients(
                highRiskPatients);

        response.setModerateRiskPatients(
                moderateRiskPatients);

        response.setLowRiskPatients(
                lowRiskPatients);

        response.setActiveCriticalPatients(
                activeCriticalPatients);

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

        return response;
    }

    // =========================================================
    // GET FACILITY-WISE MONITORING FOR REGIONAL HEAD
    // =========================================================

    public List<FacilityMonitoringResponse> getFacilityMonitoring() {

        // =====================================================
        // 1. GET LOGGED-IN USER
        // =====================================================

        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User currentUser = userRepository
                .findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Logged-in user not found"));

        // =====================================================
        // 2. ROLE CHECK
        // =====================================================

        if (currentUser.getRole() != Role.REGIONAL_HEAD) {

            throw new IllegalStateException(
                    "Only REGIONAL_HEAD can access "
                            + "regional facility monitoring");
        }

        // =====================================================
        // 3. CHECK STAFF / FACILITY
        // =====================================================

        if (currentUser.getStaff() == null
                || currentUser.getStaff().getFacility() == null) {

            throw new IllegalStateException(
                    "Regional head is not linked "
                            + "to a valid facility");
        }

        // =====================================================
        // 4. GET REGIONAL HEAD DISTRICT
        // =====================================================

        String district = currentUser
                .getStaff()
                .getFacility()
                .getDistrict();

        if (district == null || district.isBlank()) {

            throw new IllegalStateException(
                    "Regional head does not have "
                            + "a valid district assignment");
        }

        // =====================================================
        // 5. GET ONLY ACTIVE FACILITIES IN THEIR DISTRICT
        // =====================================================

        List<Facility> facilities = facilityRepository
                .findByDistrictIgnoreCaseAndStatus(
                        district,
                        FacilityStatus.ACTIVE);

        // =====================================================
        // 6. BUILD MONITORING RESPONSE FOR EACH FACILITY
        // =====================================================

        return facilities
                .stream()
                .map(
                        facilityMonitoringService::buildFacilityMonitoring)
                .toList();
    }

    // =========================================================
    // GET FACILITIES REQUIRING ATTENTION
    // =========================================================

    public List<FacilityMonitoringResponse> getFacilityAlerts() {

        return getFacilityMonitoring()
                .stream()
                .filter(response -> !"NORMAL".equals(
                        response.getAttentionLevel()))
                .sorted((a, b) -> Integer.compare(
                        getAttentionPriority(
                                a.getAttentionLevel()),
                        getAttentionPriority(
                                b.getAttentionLevel())))
                .toList();
    }

    // =========================================================
    // ATTENTION PRIORITY
    // =========================================================

    private int getAttentionPriority(
            String attentionLevel) {

        if (attentionLevel == null) {
            return 5;
        }

        return switch (attentionLevel) {

            case "CRITICAL_ATTENTION" -> 1;

            case "HIGH_ATTENTION" -> 2;

            case "WATCH" -> 3;

            case "NORMAL" -> 4;

            default -> 5;
        };
    }

    // =========================================================
    // GET ONE FACILITY DETAIL - REGIONAL HEAD
    // =========================================================

    public FacilityMonitoringResponse getFacilityDetail(
            Long facilityId) {

        if (facilityId == null) {

            throw new IllegalArgumentException(
                    "Facility ID is required");
        }

        // getFacilityMonitoring() already restricts facilities
        // to the logged-in Regional Head's district.

        return getFacilityMonitoring()
                .stream()
                .filter(facility -> facility.getFacilityId()
                        .equals(facilityId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Facility not found or "
                                + "not accessible with id: "
                                + facilityId));
    }

    // =========================================================
    // DOCTOR PERFORMANCE BY FACILITY - REGIONAL HEAD
    // =========================================================

    public List<DoctorPerformanceSummaryResponse> getDoctorPerformanceByFacility(Long facilityId) {

        if (facilityId == null) {
            throw new IllegalArgumentException(
                    "Facility ID is required");
        }

        // =====================================================
        // 1. ACCESS CHECK
        // =====================================================
        // This throws 404 if the facility is outside
        // the Regional Head's district.

        getFacilityDetail(facilityId);

        // =====================================================
        // 2. GET DOCTOR LEADERBOARD FOR FACILITY
        // =====================================================

        List<Object[]> leaderboard = performanceRepository
                .findDoctorLeaderboardByFacilityId(
                        facilityId);

        List<DoctorPerformanceSummaryResponse> result = new ArrayList<>();

        // =====================================================
        // 3. BUILD DOCTOR PERFORMANCE RESPONSE
        // =====================================================

        for (Object[] row : leaderboard) {

            Long doctorId = ((Number) row[0]).longValue();

            Integer totalPoints = row[1] == null
                    ? 0
                    : ((Number) row[1]).intValue();

            var doctor = staffRepository
                    .findById(doctorId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Doctor not found with id: "
                                    + doctorId));

            int totalCases = (int) performanceRepository
                    .countByDoctorId(doctorId);

            int rewardedCases = (int) performanceRepository
                    .countByDoctorIdAndPointsGreaterThan(
                            doctorId,
                            0);

            int neutralCases = (int) performanceRepository
                    .countByDoctorIdAndPoints(
                            doctorId,
                            0);

            int penaltyCases = (int) performanceRepository
                    .countByDoctorIdAndPointsLessThan(
                            doctorId,
                            0);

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

            response.setDoctorId(doctorId);
            response.setDoctorName(doctor.getFullName());

            response.setTotalPoints(totalPoints);
            response.setTotalCases(totalCases);

            response.setRewardedCases(rewardedCases);
            response.setNeutralCases(neutralCases);
            response.setPenaltyCases(penaltyCases);

            response.setAverageResponseTimeMinutes(
                    averageResponseTime);

            response.setPerformanceRating(
                    performanceRating);

            result.add(response);
        }

        return result;
    }
}