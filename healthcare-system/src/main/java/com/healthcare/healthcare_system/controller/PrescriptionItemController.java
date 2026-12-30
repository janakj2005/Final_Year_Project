package com.healthcare.healthcare_system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.healthcare.healthcare_system.dto.PrescriptionItemRequest;
import com.healthcare.healthcare_system.dto.PrescriptionItemResponse;
import com.healthcare.healthcare_system.service.PrescriptionItemService;
import com.healthcare.healthcare_system.dto.PrescriptionItemUpdateRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionItemController {

        private final PrescriptionItemService prescriptionItemService;

        public PrescriptionItemController(
                        PrescriptionItemService prescriptionItemService) {

                this.prescriptionItemService = prescriptionItemService;
        }

        // =========================================================
        // CREATE PRESCRIPTION
        // =========================================================

        @PostMapping
        public ResponseEntity<PrescriptionItemResponse> createPrescription(
                        @Valid @RequestBody PrescriptionItemRequest request) {

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(
                                                prescriptionItemService
                                                                .createPrescription(request));
        }

        // =========================================================
        // GET PRESCRIPTIONS FOR VISIT
        // =========================================================

        @GetMapping("/visit/{visitId}")
        public ResponseEntity<List<PrescriptionItemResponse>> getVisitPrescriptions(
                        @PathVariable Long visitId) {

                return ResponseEntity.ok(
                                prescriptionItemService
                                                .getVisitPrescriptions(visitId));
        }

        // =========================================================
        // GET PATIENT PRESCRIPTION HISTORY
        // =========================================================

        @GetMapping("/patient/{patientId}")
        public ResponseEntity<List<PrescriptionItemResponse>> getPatientPrescriptionHistory(
                        @PathVariable Long patientId) {

                return ResponseEntity.ok(
                                prescriptionItemService
                                                .getPatientPrescriptionHistory(
                                                                patientId));
        }

        // =========================================================
        // UPDATE PRESCRIPTION
        // =========================================================

        @PutMapping("/{prescriptionItemId}")
        public ResponseEntity<PrescriptionItemResponse> updatePrescription(
                        @PathVariable Long prescriptionItemId,
                        @Valid @RequestBody PrescriptionItemUpdateRequest request) {

                return ResponseEntity.ok(
                                prescriptionItemService
                                                .updatePrescription(
                                                                prescriptionItemId,
                                                                request));
        }
}