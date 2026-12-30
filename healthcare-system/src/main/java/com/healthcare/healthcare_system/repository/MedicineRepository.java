package com.healthcare.healthcare_system.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthcare.healthcare_system.entity.Medicine;

public interface MedicineRepository
        extends JpaRepository<Medicine, Long> {

    // =========================================================
    // FIND BY MEDICINE CODE
    // =========================================================

    Optional<Medicine> findByMedicineCode(
            String medicineCode);

    // =========================================================
    // DUPLICATE CHECK
    // =========================================================

    boolean existsByMedicineCode(
            String medicineCode);

    // =========================================================
    // ACTIVE MEDICINES
    // =========================================================

    List<Medicine> findByActiveTrueOrderByMedicineNameAsc();

    // =========================================================
    // SEARCH BY MEDICINE NAME
    // =========================================================

    List<Medicine>
            findByMedicineNameContainingIgnoreCaseOrderByMedicineNameAsc(
                    String medicineName);
}