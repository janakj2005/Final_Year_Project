package com.healthcare.healthcare_system.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.healthcare.healthcare_system.dto.FacilityMonitoringResponse;
import com.healthcare.healthcare_system.entity.Facility;
import com.healthcare.healthcare_system.entity.ReferralStatus;
import com.healthcare.healthcare_system.entity.Specialization;
import com.healthcare.healthcare_system.entity.VisitStatus;
import com.healthcare.healthcare_system.repository.DoctorPerformanceRepository;
import com.healthcare.healthcare_system.repository.PatientVisitRepository;
import com.healthcare.healthcare_system.repository.ReferralRepository;
import com.healthcare.healthcare_system.repository.StaffRepository;

@Service
public class FacilityMonitoringService {

    private final StaffRepository staffRepository;
    private final PatientVisitRepository visitRepository;
    private final ReferralRepository referralRepository;
    private final DoctorPerformanceRepository performanceRepository;

    public FacilityMonitoringService(
            StaffRepository staffRepository,
            PatientVisitRepository visitRepository,
            ReferralRepository referralRepository,
            DoctorPerformanceRepository performanceRepository) {

        this.staffRepository = staffRepository;
        this.visitRepository = visitRepository;
        this.referralRepository = referralRepository;
        this.performanceRepository = performanceRepository;
    }

    // =========================================================
    // BUILD MONITORING DATA FOR ONE FACILITY
    // =========================================================

    public FacilityMonitoringResponse buildFacilityMonitoring(
            Facility facility) {

        Long facilityId = facility.getId();

        FacilityMonitoringResponse response = new FacilityMonitoringResponse();

        // =====================================================
        // FACILITY INFORMATION
        // =====================================================

        response.setFacilityId(
                facility.getId());

        response.setFacilityCode(
                facility.getFacilityCode());

        response.setFacilityName(
                facility.getFacilityName());

        response.setFacilityType(
                facility.getFacilityType());

        response.setDistrict(
                facility.getDistrict());

        response.setState(
                facility.getState());

        // =====================================================
        // DOCTORS
        // =====================================================

        long totalDoctors = staffRepository
                .countByFacilityIdAndSpecializationNot(
                        facilityId,
                        Specialization.NONE);

        response.setTotalDoctors(
                totalDoctors);

        // =====================================================
        // DISTINCT PATIENTS
        // =====================================================

        long totalPatients = visitRepository
                .countDistinctPatientsByFacilityId(
                        facilityId);

        response.setTotalPatients(
                totalPatients);

        // =====================================================
        // TOTAL VISITS
        // =====================================================

        long totalVisits = visitRepository
                .countByFacilityId(
                        facilityId);

        response.setTotalVisits(
                totalVisits);

        // =====================================================
        // WAITING PATIENTS
        // =====================================================

        long waitingPatients = visitRepository
                .countByFacilityIdAndStatus(
                        facilityId,
                        VisitStatus.WAITING_FOR_DOCTOR);

        response.setWaitingPatients(
                waitingPatients);

        // =====================================================
        // PATIENTS IN CONSULTATION
        // =====================================================

        long patientsInConsultation = visitRepository
                .countByFacilityIdAndStatus(
                        facilityId,
                        VisitStatus.IN_CONSULTATION);

        response.setPatientsInConsultation(
                patientsInConsultation);

        // =====================================================
        // COMPLETED TREATMENTS
        // =====================================================

        long completedTreatments = visitRepository
                .countByFacilityIdAndStatus(
                        facilityId,
                        VisitStatus.TREATMENT_COMPLETED);

        response.setCompletedTreatments(
                completedTreatments);

        // =====================================================
        // CRITICAL RISK
        // =====================================================

        long criticalRiskPatients = visitRepository
                .countByFacilityIdAndPredictedRiskLevel(
                        facilityId,
                        "CRITICAL");

        response.setCriticalRiskPatients(
                criticalRiskPatients);

        // =====================================================
        // HIGH RISK
        // =====================================================

        long highRiskPatients = visitRepository
                .countByFacilityIdAndPredictedRiskLevel(
                        facilityId,
                        "HIGH");

        response.setHighRiskPatients(
                highRiskPatients);

        // =====================================================
        // ACTIVE CRITICAL PATIENTS
        // =====================================================

        long activeCriticalPatients = visitRepository
                .countActiveCriticalPatientsByFacilityId(
                        facilityId);

        response.setActiveCriticalPatients(
                activeCriticalPatients);

        // =====================================================
        // PENDING INCOMING REFERRALS
        // =====================================================

        long pendingReferrals = referralRepository
                .countByDestinationFacilityIdAndStatus(
                        facilityId,
                        ReferralStatus.PENDING);

        response.setPendingReferrals(
                pendingReferrals);

        // =====================================================
        // ACTIVE INCOMING REFERRALS
        // =====================================================

        long activeReferrals = referralRepository
                .countByDestinationFacilityIdAndStatusIn(
                        facilityId,
                        List.of(
                                ReferralStatus.PENDING,
                                ReferralStatus.ACCEPTED,
                                ReferralStatus.IN_TRANSIT,
                                ReferralStatus.ARRIVED));

        response.setActiveReferrals(
                activeReferrals);

        // =====================================================
        // DOCTOR PERFORMANCE CASES
        // =====================================================

        long totalPerformanceCases = performanceRepository
                .countByDoctorFacilityId(
                        facilityId);

        response.setTotalPerformanceCases(
                totalPerformanceCases);

        // =====================================================
        // AVERAGE DOCTOR RESPONSE TIME
        // =====================================================

        Double averageDoctorResponseTime = performanceRepository
                .getAverageResponseTimeByFacilityId(
                        facilityId);

        response.setAverageDoctorResponseTime(
                averageDoctorResponseTime);

        // =====================================================
        // FACILITY ATTENTION / ALERT LEVEL
        // =====================================================

        String attentionLevel;
        String attentionReason;

        // -----------------------------------------------------
        // CRITICAL ATTENTION
        // -----------------------------------------------------

        if (activeCriticalPatients >= 3) {

            attentionLevel = "CRITICAL_ATTENTION";

            attentionReason = activeCriticalPatients
                    + " active critical patients require immediate attention";
        }

        // -----------------------------------------------------
        // HIGH ATTENTION
        // -----------------------------------------------------

        else if (waitingPatients >= 5
                || pendingReferrals >= 3
                || (averageDoctorResponseTime != null
                        && averageDoctorResponseTime >= 10)) {

            attentionLevel = "HIGH_ATTENTION";

            if (waitingPatients >= 5) {

                attentionReason = waitingPatients
                        + " patients are waiting for doctors";

            } else if (pendingReferrals >= 3) {

                attentionReason = pendingReferrals
                        + " referrals are pending";

            } else {

                attentionReason = "Average doctor response time is "
                        + String.format(
                                "%.1f",
                                averageDoctorResponseTime)
                        + " minutes";
            }
        }

        // -----------------------------------------------------
        // WATCH
        // -----------------------------------------------------

        else if (activeCriticalPatients > 0
                || waitingPatients > 0
                || pendingReferrals > 0) {

            attentionLevel = "WATCH";

            if (activeCriticalPatients > 0) {

                attentionReason = activeCriticalPatients
                        + " active critical patient(s)";

            } else if (waitingPatients > 0) {

                attentionReason = waitingPatients
                        + " patient(s) waiting for doctor";

            } else {

                attentionReason = pendingReferrals
                        + " referral(s) pending";
            }
        }

        // -----------------------------------------------------
        // NORMAL
        // -----------------------------------------------------

        else {

            attentionLevel = "NORMAL";
            attentionReason = "No immediate operational alerts";
        }

        response.setAttentionLevel(
                attentionLevel);

        response.setAttentionReason(
                attentionReason);

        return response;
    }
}