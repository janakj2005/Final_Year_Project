package com.healthcare.healthcare_system.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.healthcare.healthcare_system.entity.MedicineInventory;

public interface MedicineInventoryRepository
        extends JpaRepository<MedicineInventory, Long> {

    // =========================================================
    // FACILITY INVENTORY
    // =========================================================

    List<MedicineInventory>
            findByFacilityIdOrderByExpiryDateAsc(
                    Long facilityId);

    // =========================================================
    // MEDICINE INVENTORY AT FACILITY
    // =========================================================

    List<MedicineInventory>
            findByFacilityIdAndMedicineIdOrderByExpiryDateAsc(
                    Long facilityId,
                    Long medicineId);

    // =========================================================
    // FIND SPECIFIC BATCH
    // =========================================================

    Optional<MedicineInventory>
            findByFacilityIdAndMedicineIdAndBatchNumber(
                    Long facilityId,
                    Long medicineId,
                    String batchNumber);

    // =========================================================
    // DUPLICATE BATCH CHECK
    // =========================================================

    boolean existsByFacilityIdAndMedicineIdAndBatchNumber(
            Long facilityId,
            Long medicineId,
            String batchNumber);

    // =========================================================
    // LOW STOCK
    // =========================================================

    @Query("""
            SELECT i
            FROM MedicineInventory i
            WHERE i.facility.id = :facilityId
              AND i.quantity <= i.minimumStockLevel
            ORDER BY i.quantity ASC
            """)
    List<MedicineInventory>
            findLowStockByFacilityId(
                    Long facilityId);

    // =========================================================
    // EXPIRED STOCK
    // =========================================================

    List<MedicineInventory>
            findByFacilityIdAndExpiryDateBeforeOrderByExpiryDateAsc(
                    Long facilityId,
                    LocalDate date);

    // =========================================================
    // EXPIRING BEFORE DATE
    // =========================================================

    List<MedicineInventory>
            findByFacilityIdAndExpiryDateBetweenOrderByExpiryDateAsc(
                    Long facilityId,
                    LocalDate startDate,
                    LocalDate endDate);
}