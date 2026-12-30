package com.healthcare.healthcare_system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.healthcare.healthcare_system.dto.MedicineAdministrationRequest;
import com.healthcare.healthcare_system.dto.MedicineAdministrationResponse;
import com.healthcare.healthcare_system.service.MedicineAdministrationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/medicine-administrations")
public class MedicineAdministrationController {

    private final MedicineAdministrationService administrationService;

    public MedicineAdministrationController(
            MedicineAdministrationService administrationService) {

        this.administrationService = administrationService;
    }

    // =========================================================
    // ADMINISTER MEDICINE TO PATIENT
    // =========================================================

    @PostMapping
    public ResponseEntity<MedicineAdministrationResponse> administerMedicine(
            @Valid @RequestBody MedicineAdministrationRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        administrationService
                                .administerMedicine(request));
    }

    // =========================================================
    // GET MEDICINES GIVEN DURING VISIT
    // =========================================================

    @GetMapping("/visit/{visitId}")
    public ResponseEntity<List<MedicineAdministrationResponse>> getVisitMedicineHistory(
            @PathVariable Long visitId) {

        return ResponseEntity.ok(
                administrationService
                        .getVisitMedicineHistory(
                                visitId));
    }

    // =========================================================
    // GET PATIENT MEDICINE HISTORY
    // =========================================================

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<MedicineAdministrationResponse>> getPatientMedicineHistory(
            @PathVariable Long patientId) {

        return ResponseEntity.ok(
                administrationService
                        .getPatientMedicineHistory(
                                patientId));
    }
}