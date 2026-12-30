package com.healthcare.healthcare_system.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import com.healthcare.healthcare_system.dto.DistrictMonitoringResponse;
import com.healthcare.healthcare_system.dto.DoctorPerformanceSummaryResponse;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.healthcare.healthcare_system.dto.FacilityMonitoringResponse;
import com.healthcare.healthcare_system.dto.StateHeadDashboardResponse;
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

@Service
public class StateHeadDashboardService {

    private final FacilityRepository facilityRepository;
    private final StaffRepository staffRepository;
    private final PatientVisitRepository visitRepository;
    private final ReferralRepository referralRepository;
    private final DoctorPerformanceRepository performanceRepository;
    private final UserRepository userRepository;
    private final FacilityMonitoringService facilityMonitoringService;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public StateHeadDashboardService(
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
    // GET STATE HEAD DASHBOARD
    // =========================================================

    public StateHeadDashboardResponse getDashboard() {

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

        if (currentUser.getRole() != Role.STATE_HEAD) {

            throw new IllegalStateException(
                    "Only STATE_HEAD can access "
                            + "the state dashboard");
        }

        // =====================================================
        // 3. STAFF + FACILITY CHECK
        // =====================================================

        if (currentUser.getStaff() == null
                || currentUser.getStaff().getFacility() == null) {

            throw new IllegalStateException(
                    "State head is not linked "
                            + "to a valid facility");
        }

        // =====================================================
        // 4. GET STATE FROM LOGGED-IN USER'S FACILITY
        // =====================================================

        String state = currentUser
                .getStaff()
                .getFacility()
                .getState();

        if (state == null || state.isBlank()) {

            throw new IllegalStateException(
                    "State head does not have "
                            + "a valid state assignment");
        }

        // =====================================================
        // 5. GET ALL ACTIVE FACILITIES IN STATE
        // =====================================================

        List<Facility> facilities = facilityRepository
                .findByStateIgnoreCaseAndStatus(
                        state,
                        FacilityStatus.ACTIVE);

        // =====================================================
        // 6. INITIALIZE AGGREGATES
        // =====================================================

        long totalDoctors = 0;

        long totalVisits = 0;
        long todayVisits = 0;

        long waitingPatients = 0;
        long patientsInConsultation = 0;

        long completedTreatments = 0;
        long todayCompletedTreatments = 0;

        // -----------------------------------------------------
        // REFERRALS
        // -----------------------------------------------------

        long pendingReferrals = 0;
        long activeReferrals = 0;
        long completedReferrals = 0;
        long rejectedReferrals = 0;
        long cancelledReferrals = 0;
        long todayIncomingReferrals = 0;

        // -----------------------------------------------------
        // ML RISK
        // -----------------------------------------------------

        long criticalRiskPatients = 0;
        long highRiskPatients = 0;
        long moderateRiskPatients = 0;
        long lowRiskPatients = 0;

        long activeCriticalPatients = 0;

        // -----------------------------------------------------
        // DOCTOR PERFORMANCE
        // -----------------------------------------------------

        long totalPerformanceCases = 0;
        long totalRewardedCases = 0;
        long totalNeutralCases = 0;
        long totalPenaltyCases = 0;

        // =====================================================
        // 7. TODAY DATE RANGE
        // =====================================================

        LocalDateTime startOfDay = LocalDate.now()
                .atStartOfDay();

        LocalDateTime startOfNextDay = LocalDate.now()
                .plusDays(1)
                .atStartOfDay();

        // =====================================================
        // 8. AGGREGATE ALL FACILITIES IN STATE
        // =====================================================

        for (Facility facility : facilities) {

            Long facilityId = facility.getId();

            // -------------------------------------------------
            // DOCTORS
            // -------------------------------------------------

            totalDoctors += staffRepository
                    .countByFacilityIdAndSpecializationNot(
                            facilityId,
                            Specialization.NONE);

            // -------------------------------------------------
            // VISITS
            // -------------------------------------------------

            totalVisits += visitRepository
                    .countByFacilityId(
                            facilityId);

            todayVisits += visitRepository
                    .countTodayVisitsByFacility(
                            facilityId,
                            startOfDay,
                            startOfNextDay);

            // -------------------------------------------------
            // PATIENT FLOW
            // -------------------------------------------------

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
            // ML RISK DISTRIBUTION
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

        // =====================================================
        // 9. DISTINCT PATIENTS ACROSS ENTIRE STATE
        // =====================================================

        long totalPatients = visitRepository
                .countDistinctPatientsByState(
                        state);

        // =====================================================
        // 10. STATE-WIDE AVERAGE DOCTOR RESPONSE TIME
        // =====================================================

        Double averageDoctorResponseTime = performanceRepository
                .getAverageResponseTimeByState(
                        state);

        // =====================================================
        // 11. BUILD RESPONSE
        // =====================================================

        StateHeadDashboardResponse response = new StateHeadDashboardResponse();

        response.setState(
                state);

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

        // -----------------------------------------------------
        // PATIENT FLOW
        // -----------------------------------------------------

        response.setWaitingPatients(
                waitingPatients);

        response.setPatientsInConsultation(
                patientsInConsultation);

        response.setCompletedTreatments(
                completedTreatments);

        response.setTodayCompletedTreatments(
                todayCompletedTreatments);

        // -----------------------------------------------------
        // REFERRALS
        // -----------------------------------------------------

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

        // -----------------------------------------------------
        // ML RISK
        // -----------------------------------------------------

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

        // -----------------------------------------------------
        // DOCTOR PERFORMANCE
        // -----------------------------------------------------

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
    // GET FACILITY-WISE MONITORING FOR STATE HEAD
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

        if (currentUser.getRole() != Role.STATE_HEAD) {

            throw new IllegalStateException(
                    "Only STATE_HEAD can access "
                            + "state facility monitoring");
        }

        // =====================================================
        // 3. STAFF + FACILITY CHECK
        // =====================================================

        if (currentUser.getStaff() == null
                || currentUser.getStaff().getFacility() == null) {

            throw new IllegalStateException(
                    "State head is not linked "
                            + "to a valid facility");
        }

        // =====================================================
        // 4. GET STATE
        // =====================================================

        String state = currentUser
                .getStaff()
                .getFacility()
                .getState();

        if (state == null || state.isBlank()) {

            throw new IllegalStateException(
                    "State head does not have "
                            + "a valid state assignment");
        }

        // =====================================================
        // 5. GET ACTIVE FACILITIES IN STATE
        // =====================================================

        List<Facility> facilities = facilityRepository
                .findByStateIgnoreCaseAndStatus(
                        state,
                        FacilityStatus.ACTIVE);

        // =====================================================
        // 6. BUILD FACILITY MONITORING DATA
        // =====================================================

        return facilities
                .stream()
                .map(
                        facilityMonitoringService::buildFacilityMonitoring)
                .toList();
    }

    // =========================================================
    // GET FACILITIES REQUIRING ATTENTION - STATE HEAD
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
    // GET DISTRICT-WISE MONITORING - STATE HEAD
    // =========================================================

    public List<DistrictMonitoringResponse> getDistrictMonitoring() {

        // Get facility-wise data already restricted
        // to the logged-in State Head's state
        List<FacilityMonitoringResponse> facilities = getFacilityMonitoring();

        Map<String, List<FacilityMonitoringResponse>> facilitiesByDistrict = new LinkedHashMap<>();

        // =====================================================
        // 1. GROUP FACILITIES BY DISTRICT
        // =====================================================

        for (FacilityMonitoringResponse facility : facilities) {

            facilitiesByDistrict
                    .computeIfAbsent(
                            facility.getDistrict(),
                            key -> new ArrayList<>())
                    .add(facility);
        }

        // =====================================================
        // 2. BUILD DISTRICT RESPONSES
        // =====================================================

        List<DistrictMonitoringResponse> result = new ArrayList<>();

        for (Map.Entry<String, List<FacilityMonitoringResponse>> entry : facilitiesByDistrict.entrySet()) {

            String district = entry.getKey();

            List<FacilityMonitoringResponse> districtFacilities = entry.getValue();

            DistrictMonitoringResponse response = new DistrictMonitoringResponse();

            response.setDistrict(district);

            response.setTotalFacilities(
                    districtFacilities.size());

            // =================================================
            // AGGREGATE FACILITY VALUES
            // =================================================

            long totalDoctors = districtFacilities
                    .stream()
                    .mapToLong(
                            FacilityMonitoringResponse::getTotalDoctors)
                    .sum();

            long totalVisits = districtFacilities
                    .stream()
                    .mapToLong(
                            FacilityMonitoringResponse::getTotalVisits)
                    .sum();

            long waitingPatients = districtFacilities
                    .stream()
                    .mapToLong(
                            FacilityMonitoringResponse::getWaitingPatients)
                    .sum();

            long patientsInConsultation = districtFacilities
                    .stream()
                    .mapToLong(
                            FacilityMonitoringResponse::getPatientsInConsultation)
                    .sum();

            long completedTreatments = districtFacilities
                    .stream()
                    .mapToLong(
                            FacilityMonitoringResponse::getCompletedTreatments)
                    .sum();

            long criticalRiskPatients = districtFacilities
                    .stream()
                    .mapToLong(
                            FacilityMonitoringResponse::getCriticalRiskPatients)
                    .sum();

            long highRiskPatients = districtFacilities
                    .stream()
                    .mapToLong(
                            FacilityMonitoringResponse::getHighRiskPatients)
                    .sum();

            long activeCriticalPatients = districtFacilities
                    .stream()
                    .mapToLong(
                            FacilityMonitoringResponse::getActiveCriticalPatients)
                    .sum();

            long pendingReferrals = districtFacilities
                    .stream()
                    .mapToLong(
                            FacilityMonitoringResponse::getPendingReferrals)
                    .sum();

            long activeReferrals = districtFacilities
                    .stream()
                    .mapToLong(
                            FacilityMonitoringResponse::getActiveReferrals)
                    .sum();

            long facilitiesRequiringAttention = districtFacilities
                    .stream()
                    .filter(facility -> !"NORMAL".equals(
                            facility
                                    .getAttentionLevel()))
                    .count();

            // =================================================
            // DISTRICT ATTENTION LEVEL
            // =================================================

            String attentionLevel;
            String attentionReason;

            boolean hasCritical = districtFacilities
                    .stream()
                    .anyMatch(facility -> "CRITICAL_ATTENTION".equals(
                            facility.getAttentionLevel()));

            boolean hasHighAttention = districtFacilities
                    .stream()
                    .anyMatch(facility -> "HIGH_ATTENTION".equals(
                            facility.getAttentionLevel()));

            boolean hasWatch = districtFacilities
                    .stream()
                    .anyMatch(facility -> "WATCH".equals(
                            facility.getAttentionLevel()));

            // -------------------------------------------------
            // DETERMINE HIGHEST ATTENTION LEVEL
            // -------------------------------------------------

            if (hasCritical) {

                attentionLevel = "CRITICAL_ATTENTION";

                attentionReason = facilitiesRequiringAttention
                        + " facility(s) require attention";

            } else if (hasHighAttention) {

                attentionLevel = "HIGH_ATTENTION";

                attentionReason = facilitiesRequiringAttention
                        + " facility(s) require attention";

            } else if (hasWatch) {

                attentionLevel = "WATCH";

                attentionReason = facilitiesRequiringAttention
                        + " facility(s) require monitoring";

            } else {

                attentionLevel = "NORMAL";

                attentionReason = "No facilities currently require attention";
            }

            // =================================================
            // DISTINCT PATIENTS
            // =================================================

            long totalPatients = visitRepository
                    .countDistinctPatientsByDistrict(
                            district);

            // =================================================
            // SET VALUES
            // =================================================

            response.setTotalDoctors(totalDoctors);
            response.setTotalPatients(totalPatients);
            response.setTotalVisits(totalVisits);

            response.setWaitingPatients(waitingPatients);

            response.setPatientsInConsultation(
                    patientsInConsultation);

            response.setCompletedTreatments(
                    completedTreatments);

            response.setCriticalRiskPatients(
                    criticalRiskPatients);

            response.setHighRiskPatients(
                    highRiskPatients);

            response.setActiveCriticalPatients(
                    activeCriticalPatients);

            response.setPendingReferrals(
                    pendingReferrals);

            response.setActiveReferrals(
                    activeReferrals);

            response.setFacilitiesRequiringAttention(
                    facilitiesRequiringAttention);

            response.setAttentionLevel(
                    attentionLevel);

            response.setAttentionReason(
                    attentionReason);

            result.add(response);
        }
        return result;
    }

    // =========================================================
    // GET FACILITIES BY DISTRICT - STATE HEAD DRILL-DOWN
    // =========================================================

    public List<FacilityMonitoringResponse> getFacilitiesByDistrict(String district) {

        // =====================================================
        // 1. VALIDATE DISTRICT
        // =====================================================

        if (district == null || district.isBlank()) {

            throw new IllegalArgumentException(
                    "District is required");
        }

        // =====================================================
        // 2. GET FACILITIES ALREADY RESTRICTED TO STATE
        // =====================================================

        List<FacilityMonitoringResponse> facilities = getFacilityMonitoring();

        // =====================================================
        // 3. FILTER ONLY REQUESTED DISTRICT
        // =====================================================

        List<FacilityMonitoringResponse> districtFacilities = facilities
                .stream()
                .filter(facility -> facility.getDistrict() != null
                        && facility.getDistrict()
                                .equalsIgnoreCase(
                                        district.trim()))
                .toList();

        // =====================================================
        // 4. DISTRICT NOT FOUND IN STATE
        // =====================================================

        if (districtFacilities.isEmpty()) {

            throw new ResourceNotFoundException(
                    "No active facilities found in district: "
                            + district);
        }

        return districtFacilities;
    }

    // =========================================================
    // GET ONE FACILITY DETAIL - STATE HEAD
    // =========================================================

    public FacilityMonitoringResponse getFacilityDetail(
            Long facilityId) {

        if (facilityId == null) {
            throw new IllegalArgumentException(
                    "Facility ID is required");
        }

        // Get facilities already restricted to
        // the logged-in State Head's state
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
    // DOCTOR PERFORMANCE BY FACILITY - STATE HEAD
    // =========================================================

    public List<DoctorPerformanceSummaryResponse> getDoctorPerformanceByFacility(Long facilityId) {

        if (facilityId == null) {

            throw new IllegalArgumentException(
                    "Facility ID is required");
        }

        // =====================================================
        // 1. ACCESS CHECK
        // =====================================================
        // getFacilityDetail() ensures the facility belongs
        // to the logged-in State Head's state.

        getFacilityDetail(facilityId);

        // =====================================================
        // 2. GET FACILITY DOCTOR LEADERBOARD
        // =====================================================

        List<Object[]> leaderboard = performanceRepository
                .findDoctorLeaderboardByFacilityId(
                        facilityId);

        List<DoctorPerformanceSummaryResponse> result = new ArrayList<>();

        // =====================================================
        // 3. BUILD DOCTOR PERFORMANCE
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