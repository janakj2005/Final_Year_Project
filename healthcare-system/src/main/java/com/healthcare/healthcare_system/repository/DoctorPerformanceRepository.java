package com.healthcare.healthcare_system.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.healthcare.healthcare_system.entity.DoctorPerformance;

public interface DoctorPerformanceRepository
                extends JpaRepository<DoctorPerformance, Long> {

        // =========================================================
        // BASIC PERFORMANCE OPERATIONS
        // =========================================================

        // Check whether points were already calculated for a visit
        boolean existsByVisitId(Long visitId);

        // Get performance record for a particular visit
        Optional<DoctorPerformance> findByVisitId(Long visitId);

        // Doctor performance history
        List<DoctorPerformance> findByDoctorIdOrderByCreatedAtDesc(
                        Long doctorId);

        // =========================================================
        // FACILITY PERFORMANCE STATISTICS
        // =========================================================

        // Total performance cases
        long countByDoctorFacilityId(
                        Long facilityId);

        // Rewarded cases
        long countByDoctorFacilityIdAndPointsGreaterThan(
                        Long facilityId,
                        Integer points);

        // Neutral cases
        long countByDoctorFacilityIdAndPoints(
                        Long facilityId,
                        Integer points);

        // Penalty cases
        long countByDoctorFacilityIdAndPointsLessThan(
                        Long facilityId,
                        Integer points);

        // Average response time for facility
        @Query("""
                        SELECT COALESCE(
                            AVG(p.responseTimeMinutes), 0.0
                        )
                        FROM DoctorPerformance p
                        WHERE p.doctor.facility.id = :facilityId
                        """)
        Double getAverageResponseTimeByFacilityId(
                        Long facilityId);

        // =========================================================
        // DOCTOR PERFORMANCE STATISTICS
        // =========================================================

        // Total cases for one doctor
        long countByDoctorId(
                        Long doctorId);

        // Rewarded cases for one doctor
        long countByDoctorIdAndPointsGreaterThan(
                        Long doctorId,
                        Integer points);

        // Penalty cases for one doctor
        long countByDoctorIdAndPointsLessThan(
                        Long doctorId,
                        Integer points);

        // Neutral cases for one doctor
        long countByDoctorIdAndPoints(
                        Long doctorId,
                        Integer points);

        // Average response time for one doctor
        @Query("""
                        SELECT COALESCE(
                            AVG(p.responseTimeMinutes), 0.0
                        )
                        FROM DoctorPerformance p
                        WHERE p.doctor.id = :doctorId
                        """)
        Double getAverageResponseTimeByDoctorId(
                        Long doctorId);

        // =========================================================
        // GLOBAL DOCTOR LEADERBOARD
        // =========================================================

        @Query("""
                        SELECT p.doctor.id, SUM(p.points)
                        FROM DoctorPerformance p
                        GROUP BY p.doctor.id
                        ORDER BY SUM(p.points) DESC
                        """)
        List<Object[]> findDoctorLeaderboard();

        // =========================================================
        // FACILITY DOCTOR LEADERBOARD
        // =========================================================

        @Query("""
                        SELECT p.doctor.id, SUM(p.points)
                        FROM DoctorPerformance p
                        WHERE p.doctor.facility.id = :facilityId
                        GROUP BY p.doctor.id
                        ORDER BY SUM(p.points) DESC
                        """)
        List<Object[]> findDoctorLeaderboardByFacilityId(
                        Long facilityId);

        // =========================================================
        // TOTAL POINTS FOR ONE DOCTOR
        // =========================================================

        @Query("""
                        SELECT COALESCE(SUM(p.points), 0)
                        FROM DoctorPerformance p
                        WHERE p.doctor.id = :doctorId
                        """)
        Integer getTotalPointsByDoctorId(
                        Long doctorId);

        // =========================================================
        // AVERAGE RESPONSE TIME BY DISTRICT
        // Used by REGIONAL_HEAD dashboard
        // =========================================================

        @Query("""
                        SELECT COALESCE(
                            AVG(p.responseTimeMinutes), 0.0
                        )
                        FROM DoctorPerformance p
                        WHERE LOWER(p.doctor.facility.district) = LOWER(:district)
                        """)
        Double getAverageResponseTimeByDistrict(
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

        // =========================================================
        // AVERAGE RESPONSE TIME BY STATE
        // Used by STATE_HEAD dashboard
        // =========================================================

        @Query("""
                        SELECT COALESCE(
                            AVG(p.responseTimeMinutes), 0.0
                        )
                        FROM DoctorPerformance p
                        WHERE LOWER(p.doctor.facility.state) = LOWER(:state)
                        """)
        Double getAverageResponseTimeByState(
                        String state);
}