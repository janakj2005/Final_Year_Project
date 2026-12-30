package com.healthcare.healthcare_system.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.healthcare.healthcare_system.dto.MedicineRequest;
import com.healthcare.healthcare_system.dto.MedicineResponse;
import com.healthcare.healthcare_system.entity.Medicine;
import com.healthcare.healthcare_system.exception.DuplicateResourceException;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.MedicineRepository;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;

    public MedicineService(
            MedicineRepository medicineRepository) {

        this.medicineRepository = medicineRepository;
    }

    // =========================================================
    // CREATE MEDICINE
    // =========================================================

    @Transactional
    public MedicineResponse createMedicine(
            MedicineRequest request) {

        String medicineCode =
                request.getMedicineCode().trim();

        if (medicineRepository
                .existsByMedicineCode(medicineCode)) {

            throw new DuplicateResourceException(
                    "Medicine already exists with code: "
                            + medicineCode);
        }

        Medicine medicine = new Medicine();

        medicine.setMedicineCode(medicineCode);

        medicine.setMedicineName(
                request.getMedicineName().trim());

        medicine.setGenericName(
                request.getGenericName());

        medicine.setManufacturer(
                request.getManufacturer());

        medicine.setCategory(
                request.getCategory());

        medicine.setDosageForm(
                request.getDosageForm());

        medicine.setStrength(
                request.getStrength());

        medicine.setActive(true);

        Medicine saved =
                medicineRepository.save(medicine);

        return mapToResponse(saved);
    }

    // =========================================================
    // GET ALL ACTIVE MEDICINES
    // =========================================================

    public List<MedicineResponse>
            getActiveMedicines() {

        return medicineRepository
                .findByActiveTrueOrderByMedicineNameAsc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // =========================================================
    // GET MEDICINE BY ID
    // =========================================================

    public MedicineResponse getMedicineById(
            Long medicineId) {

        Medicine medicine =
                medicineRepository
                        .findById(medicineId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Medicine not found with id: "
                                                + medicineId));

        return mapToResponse(medicine);
    }

    // =========================================================
    // SEARCH MEDICINE
    // =========================================================

    public List<MedicineResponse> searchMedicines(
            String name) {

        return medicineRepository
                .findByMedicineNameContainingIgnoreCaseOrderByMedicineNameAsc(
                        name)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // =========================================================
    // MAP ENTITY -> RESPONSE
    // =========================================================

    private MedicineResponse mapToResponse(
            Medicine medicine) {

        MedicineResponse response =
                new MedicineResponse();

        response.setId(
                medicine.getId());

        response.setMedicineCode(
                medicine.getMedicineCode());

        response.setMedicineName(
                medicine.getMedicineName());

        response.setGenericName(
                medicine.getGenericName());

        response.setManufacturer(
                medicine.getManufacturer());

        response.setCategory(
                medicine.getCategory());

        response.setDosageForm(
                medicine.getDosageForm());

        response.setStrength(
                medicine.getStrength());

        response.setActive(
                medicine.getActive());

        response.setCreatedAt(
                medicine.getCreatedAt());

        return response;
    }
}