package com.healthcare.healthcare_system.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.healthcare.healthcare_system.entity.VisitStatus;

import com.healthcare.healthcare_system.entity.PatientVisit;

public interface PatientVisitRepository
                extends JpaRepository<PatientVisit, Long> {

        // =========================================================
        // FIND VISIT BY VISIT NUMBER
        // =========================================================

        Optional<PatientVisit> findByVisitNumber(
                        String visitNumber);

        boolean existsBySourceReferralId(Long referralId);

        // =========================================================
        // PATIENT VISIT HISTORY
        // =========================================================

        List<PatientVisit> findByPatientIdOrderByVisitTimeDesc(
                        Long patientId);

        long countByFacilityIdAndStatus(
                        Long facilityId,
                        VisitStatus status);

        long countByFacilityIdAndPredictedRiskLevel(
                        Long facilityId,
                        String predictedRiskLevel);

        long countByFacilityId(Long facilityId);

        // =========================================================
        // INTELLIGENT PATIENT PRIORITY QUEUE
        //
        // Priority:
        //
        // 1 -> CRITICAL
        // 2 -> HIGH
        // 3 -> MODERATE
        // 4 -> LOW
        //
        // If two patients have the same risk,
        // the earlier patient is shown first.
        // =========================================================

        @Query("""
                        SELECT v
                        FROM PatientVisit v
                        WHERE v.status = com.healthcare.healthcare_system.entity.VisitStatus.WAITING_FOR_DOCTOR
                          AND v.predictedRiskLevel IS NOT NULL
                        ORDER BY
                            CASE v.predictedRiskLevel
                                WHEN 'CRITICAL' THEN 1
                                WHEN 'HIGH' THEN 2
                                WHEN 'MODERATE' THEN 3
                                WHEN 'LOW' THEN 4
                                ELSE 5
                            END,
                            v.visitTime ASC
                        """)
        List<PatientVisit> findAllByPriority();

        @Query("""
                        SELECT COUNT(v)
                        FROM PatientVisit v
                        WHERE v.facility.id = :facilityId
                          AND v.visitTime >= :startOfDay
                          AND v.visitTime < :startOfNextDay
                        """)
        long countTodayVisitsByFacility(
                        Long facilityId,
                        LocalDateTime startOfDay,
                        LocalDateTime startOfNextDay);

        @Query("""
                        SELECT COUNT(DISTINCT v.patient.id)
                        FROM PatientVisit v
                        WHERE v.facility.id = :facilityId
                        """)
        long countDistinctPatientsByFacilityId(
                        Long facilityId);

        // =========================================================
        // FACILITY-SPECIFIC PRIORITY QUEUE
        // =========================================================

        @Query("""
                        SELECT v
                        FROM PatientVisit v
                        WHERE v.facility.id = :facilityId
                          AND v.predictedRiskLevel IS NOT NULL
                        ORDER BY
                            CASE v.predictedRiskLevel
                                WHEN 'CRITICAL' THEN 1
                                WHEN 'HIGH' THEN 2
                                WHEN 'MODERATE' THEN 3
                                WHEN 'LOW' THEN 4
                                ELSE 5
                            END,
                            v.visitTime ASC
                        """)
        List<PatientVisit> findByFacilityIdOrderByPriority(
                        Long facilityId);

        @Query("""
                        SELECT COUNT(v)
                        FROM PatientVisit v
                        WHERE v.facility.id = :facilityId
                          AND v.status = :status
                          AND v.treatmentCompletedAt >= :startOfDay
                          AND v.treatmentCompletedAt < :startOfNextDay
                        """)
        long countTodayCompletedTreatments(
                        Long facilityId,
                        VisitStatus status,
                        LocalDateTime startOfDay,
                        LocalDateTime startOfNextDay);

        @Query("""
                        SELECT COUNT(v)
                        FROM PatientVisit v
                        WHERE v.facility.id = :facilityId
                          AND v.visitTime >= :startTime
                          AND v.visitTime < :endTime
                        """)
        long countVisitsByFacilityAndDateRange(
                        Long facilityId,
                        LocalDateTime startTime,
                        LocalDateTime endTime);

        @Query("""
                        SELECT COUNT(v)
                        FROM PatientVisit v
                        WHERE v.facility.id = :facilityId
                          AND v.status = :status
                          AND v.treatmentCompletedAt >= :startTime
                          AND v.treatmentCompletedAt < :endTime
                        """)
        long countCompletedTreatmentsByFacilityAndDateRange(
                        Long facilityId,
                        VisitStatus status,
                        LocalDateTime startTime,
                        LocalDateTime endTime);

        @Query("""
                        SELECT COUNT(v)
                        FROM PatientVisit v
                        WHERE v.facility.id = :facilityId
                          AND v.predictedRiskLevel = 'CRITICAL'
                          AND v.status NOT IN (
                              com.healthcare.healthcare_system.entity.VisitStatus.TREATMENT_COMPLETED,
                              com.healthcare.healthcare_system.entity.VisitStatus.CLOSED
                          )
                        """)
        long countActiveCriticalPatientsByFacilityId(
                        Long facilityId);

        @Query("""
                        SELECT v
                        FROM PatientVisit v
                        WHERE v.facility.id = :facilityId
                          AND v.predictedRiskLevel = 'CRITICAL'
                          AND v.status NOT IN (
                              com.healthcare.healthcare_system.entity.VisitStatus.TREATMENT_COMPLETED,
                              com.healthcare.healthcare_system.entity.VisitStatus.CLOSED
                          )
                        ORDER BY v.visitTime ASC
                        """)
        List<PatientVisit> findActiveCriticalPatientsByFacilityId(
                        Long facilityId);

        // =========================================================
        // WAITING PATIENTS BY FACILITY
        // =========================================================

        List<PatientVisit> findByFacilityIdAndStatusOrderByWaitingForDoctorAtAsc(
                        Long facilityId,
                        VisitStatus status);

        // =========================================================
        // PATIENTS CURRENTLY IN CONSULTATION
        // =========================================================

        List<PatientVisit> findByFacilityIdAndStatusOrderByConsultationStartedAtAsc(
                        Long facilityId,
                        VisitStatus status);

        // =========================================================
        // RECENT COMPLETED TREATMENTS
        // =========================================================

        List<PatientVisit> findTop10ByFacilityIdAndStatusOrderByTreatmentCompletedAtDesc(
                        Long facilityId,
                        VisitStatus status);

        // =========================================================
        // DISTINCT PATIENTS BY DISTRICT
        // Used by REGIONAL_HEAD dashboard
        // =========================================================

        @Query("""
                        SELECT COUNT(DISTINCT v.patient.id)
                        FROM PatientVisit v
                        WHERE LOWER(v.facility.district) = LOWER(:district)
                        """)
        long countDistinctPatientsByDistrict(
                        String district);

        // =========================================================
        // DISTINCT PATIENTS BY STATE
        // Used by STATE_HEAD dashboard
        // =========================================================

        @Query("""
                        SELECT COUNT(DISTINCT v.patient.id)
                        FROM PatientVisit v
                        WHERE LOWER(v.facility.state) = LOWER(:state)
                        """)
        long countDistinctPatientsByState(
                        String state);
}