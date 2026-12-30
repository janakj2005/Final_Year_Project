package com.healthcare.healthcare_system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthcare.healthcare_system.entity.MedicineInventoryTransaction;

public interface MedicineInventoryTransactionRepository
        extends JpaRepository<MedicineInventoryTransaction, Long> {

    // =========================================================
    // TRANSACTIONS FOR A SPECIFIC INVENTORY BATCH
    // =========================================================

    List<MedicineInventoryTransaction>
            findByInventoryIdOrderByCreatedAtDesc(
                    Long inventoryId);

    // =========================================================
    // ALL TRANSACTIONS FOR A FACILITY
    // =========================================================

    List<MedicineInventoryTransaction>
            findByInventoryFacilityIdOrderByCreatedAtDesc(
                    Long facilityId);
}