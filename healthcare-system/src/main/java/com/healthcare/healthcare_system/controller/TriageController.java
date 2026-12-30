package com.healthcare.healthcare_system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.healthcare.healthcare_system.dto.DiagnosisRequest;

import com.healthcare.healthcare_system.dto.TriageRequest;
import com.healthcare.healthcare_system.dto.TriageResponse;
import com.healthcare.healthcare_system.service.TriageService;
import com.healthcare.healthcare_system.dto.DoctorAcceptRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/triage")
public class TriageController {

        private final TriageService triageService;

        public TriageController(
                        TriageService triageService) {

                this.triageService = triageService;
        }

        // =========================================================
        // CREATE TRIAGE
        // =========================================================

        @PostMapping
        public ResponseEntity<TriageResponse> createTriage(
                        @Valid @RequestBody TriageRequest request) {

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(
                                                triageService.createTriage(request));
        }

        // =========================================================
        // GET ALL VISITS
        // =========================================================

        @GetMapping
        public ResponseEntity<List<TriageResponse>> getAllVisits() {

                return ResponseEntity.ok(
                                triageService.getAllVisits());
        }

        // =========================================================
        // DOCTOR ACCEPT PATIENT
        // =========================================================

        @PatchMapping("/{visitId}/accept")
        public ResponseEntity<TriageResponse> acceptPatient(
                        @PathVariable Long visitId,
                        @Valid @RequestBody DoctorAcceptRequest request) {

                return ResponseEntity.ok(
                                triageService.acceptPatient(
                                                visitId,
                                                request));
        }

        // =========================================================
        // DOCTOR SUBMIT DIAGNOSIS
        // =========================================================

        @PatchMapping("/{visitId}/diagnose")
        public ResponseEntity<TriageResponse> diagnosePatient(
                        @PathVariable Long visitId,
                        @Valid @RequestBody DiagnosisRequest request) {

                return ResponseEntity.ok(
                                triageService.diagnosePatient(
                                                visitId,
                                                request));
        }

        // =========================================================
        // GLOBAL PRIORITY QUEUE
        // =========================================================

        @GetMapping("/priority")
        public ResponseEntity<List<TriageResponse>> getPriorityQueue() {

                return ResponseEntity.ok(
                                triageService.getPriorityQueue());
        }

        // =========================================================
        // FACILITY PRIORITY QUEUE
        // =========================================================

        @GetMapping("/priority/facility/{facilityId}")
        public ResponseEntity<List<TriageResponse>> getFacilityPriorityQueue(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                triageService.getFacilityPriorityQueue(
                                                facilityId));
        }

        // =========================================================
        // GET VISIT BY ID
        // =========================================================

        @GetMapping("/{id}")
        public ResponseEntity<TriageResponse> getVisitById(
                        @PathVariable Long id) {

                return ResponseEntity.ok(
                                triageService.getVisitById(id));
        }

        // =========================================================
        // GET VISIT BY VISIT NUMBER
        // =========================================================

        @GetMapping("/number/{visitNumber}")
        public ResponseEntity<TriageResponse> getVisitByNumber(
                        @PathVariable String visitNumber) {

                return ResponseEntity.ok(
                                triageService.getVisitByNumber(
                                                visitNumber));
        }

        // =========================================================
        // COMPLETE TREATMENT
        // =========================================================

        @PatchMapping("/{visitId}/complete-treatment")
        public ResponseEntity<TriageResponse> completeTreatment(
                        @PathVariable Long visitId) {

                return ResponseEntity.ok(
                                triageService.completeTreatment(visitId));
        }

        // =========================================================
        // GET VISITS OF ONE PATIENT
        // =========================================================

        @GetMapping("/patient/{patientId}")
        public ResponseEntity<List<TriageResponse>> getPatientVisits(
                        @PathVariable Long patientId) {

                return ResponseEntity.ok(
                                triageService.getPatientVisits(
                                                patientId));
        }
}