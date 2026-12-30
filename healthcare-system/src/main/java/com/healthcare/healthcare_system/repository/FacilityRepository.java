package com.healthcare.healthcare_system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthcare.healthcare_system.entity.Facility;
import com.healthcare.healthcare_system.entity.FacilityStatus;

public interface FacilityRepository
        extends JpaRepository<Facility, Long> {

    // =========================================================
    // FACILITY CODE
    // =========================================================

    boolean existsByFacilityCode(
            String facilityCode);

    java.util.Optional<Facility> findByFacilityCode(
            String facilityCode);

    // =========================================================
    // FACILITIES BY DISTRICT
    // Used by REGIONAL_HEAD
    // =========================================================

    List<Facility> findByDistrictIgnoreCase(
            String district);

    // =========================================================
    // ACTIVE FACILITIES BY DISTRICT
    // =========================================================

    List<Facility> findByDistrictIgnoreCaseAndStatus(
            String district,
            FacilityStatus status);

    // =========================================================
    // FACILITIES BY STATE
    // Used by STATE_HEAD
    // =========================================================

    List<Facility> findByStateIgnoreCase(
            String state);

    // =========================================================
    // ACTIVE FACILITIES BY STATE
    // =========================================================

    List<Facility> findByStateIgnoreCaseAndStatus(
            String state,
            FacilityStatus status);
}