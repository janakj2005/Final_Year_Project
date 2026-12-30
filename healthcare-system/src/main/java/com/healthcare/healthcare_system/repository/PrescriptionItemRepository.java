package com.healthcare.healthcare_system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthcare.healthcare_system.entity.PrescriptionItem;

public interface PrescriptionItemRepository
        extends JpaRepository<PrescriptionItem, Long> {

    // =========================================================
    // PRESCRIPTIONS FOR A VISIT
    // =========================================================

    List<PrescriptionItem> findByVisitIdOrderByPrescribedAtDesc(
            Long visitId);

    // =========================================================
    // COMPLETE PRESCRIPTION HISTORY OF A PATIENT
    // STATE-LEVEL ACCESS
    // =========================================================

    List<PrescriptionItem> findByVisitPatientIdOrderByPrescribedAtDesc(
            Long patientId);

    // =========================================================
    // PRESCRIPTIONS FOR A PARTICULAR MEDICINE
    // =========================================================

    List<PrescriptionItem> findByMedicineIdOrderByPrescribedAtDesc(
            Long medicineId);

    // =========================================================
    // DUPLICATE PRESCRIPTION CHECK
    // =========================================================

    boolean existsByVisitIdAndMedicineId(
            Long visitId,
            Long medicineId);

    // =========================================================
    // PATIENT HISTORY - FACILITY LEVEL
    // =========================================================

    List<PrescriptionItem>
            findByVisitPatientIdAndVisitFacilityIdOrderByPrescribedAtDesc(
                    Long patientId,
                    Long facilityId);

    // =========================================================
    // PATIENT HISTORY - DISTRICT LEVEL
    // =========================================================

    List<PrescriptionItem>
            findByVisitPatientIdAndVisitFacilityDistrictIgnoreCaseOrderByPrescribedAtDesc(
                    Long patientId,
                    String district);
}