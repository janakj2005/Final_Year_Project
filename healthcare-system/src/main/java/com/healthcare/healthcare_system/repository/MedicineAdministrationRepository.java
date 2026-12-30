package com.healthcare.healthcare_system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.healthcare.healthcare_system.entity.MedicineAdministration;

public interface MedicineAdministrationRepository
        extends JpaRepository<MedicineAdministration, Long> {

    // =========================================================
    // MEDICINES GIVEN DURING A VISIT
    // =========================================================

    List<MedicineAdministration>
            findByVisitIdOrderByAdministeredAtDesc(
                    Long visitId);

    // =========================================================
    // MEDICINE ADMINISTRATION BY PATIENT
    // STATE-LEVEL / COMPLETE HISTORY
    // =========================================================

    List<MedicineAdministration>
            findByVisitPatientIdOrderByAdministeredAtDesc(
                    Long patientId);

    // =========================================================
    // ADMINISTRATION FROM AN INVENTORY BATCH
    // =========================================================

    List<MedicineAdministration>
            findByInventoryIdOrderByAdministeredAtDesc(
                    Long inventoryId);

    // =========================================================
    // TOTAL QUANTITY DISPENSED FOR A PRESCRIPTION
    // =========================================================

    @Query("""
            SELECT COALESCE(SUM(a.quantity), 0)
            FROM MedicineAdministration a
            WHERE a.prescriptionItem.id = :prescriptionItemId
            """)
    Long getTotalDispensedQuantity(
            @Param("prescriptionItemId")
            Long prescriptionItemId);

    // =========================================================
    // PATIENT MEDICINE HISTORY - FACILITY LEVEL
    // =========================================================

    List<MedicineAdministration>
            findByVisitPatientIdAndVisitFacilityIdOrderByAdministeredAtDesc(
                    Long patientId,
                    Long facilityId);

    // =========================================================
    // PATIENT MEDICINE HISTORY - DISTRICT LEVEL
    // =========================================================

    List<MedicineAdministration>
            findByVisitPatientIdAndVisitFacilityDistrictIgnoreCaseOrderByAdministeredAtDesc(
                    Long patientId,
                    String district);
}