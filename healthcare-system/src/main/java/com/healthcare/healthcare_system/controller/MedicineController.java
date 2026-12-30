package com.healthcare.healthcare_system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.healthcare.healthcare_system.dto.MedicineRequest;
import com.healthcare.healthcare_system.dto.MedicineResponse;
import com.healthcare.healthcare_system.service.MedicineService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    private final MedicineService medicineService;

    public MedicineController(
            MedicineService medicineService) {

        this.medicineService = medicineService;
    }

    // =========================================================
    // CREATE MEDICINE
    // =========================================================

    @PostMapping
    public ResponseEntity<MedicineResponse> createMedicine(
            @Valid @RequestBody MedicineRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        medicineService
                                .createMedicine(request));
    }

    // =========================================================
    // GET ALL ACTIVE MEDICINES
    // =========================================================

    @GetMapping
    public ResponseEntity<List<MedicineResponse>>
            getActiveMedicines() {

        return ResponseEntity.ok(
                medicineService
                        .getActiveMedicines());
    }

    // =========================================================
    // GET MEDICINE BY ID
    // =========================================================

    @GetMapping("/{medicineId}")
    public ResponseEntity<MedicineResponse>
            getMedicineById(
                    @PathVariable Long medicineId) {

        return ResponseEntity.ok(
                medicineService
                        .getMedicineById(medicineId));
    }

    // =========================================================
    // SEARCH MEDICINES
    // =========================================================

    @GetMapping("/search")
    public ResponseEntity<List<MedicineResponse>>
            searchMedicines(
                    @RequestParam String name) {

        return ResponseEntity.ok(
                medicineService
                        .searchMedicines(name));
    }
}