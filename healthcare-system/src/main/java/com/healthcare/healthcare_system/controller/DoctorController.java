package com.healthcare.healthcare_system.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.healthcare.healthcare_system.dto.TriageResponse;
import com.healthcare.healthcare_system.service.DoctorService;

import com.healthcare.healthcare_system.dto.DiagnosisRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/doctor")
public class DoctorController {

        private final DoctorService doctorService;

        public DoctorController(
                        DoctorService doctorService) {

                this.doctorService = doctorService;
        }

        // =========================================================
        // CREATE GH VISIT FROM COMPLETED REFERRAL
        // =========================================================

        @PostMapping("/referrals/{referralId}/create-gh-visit")
        public ResponseEntity<TriageResponse> createGhVisitFromReferral(
                        @PathVariable Long referralId) {

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(
                                                doctorService
                                                                .createGhVisitFromReferral(
                                                                                referralId));
        }

        // =========================================================
        // ASSIGN DOCTOR TO VISIT
        // =========================================================

        @PatchMapping("/visits/{visitId}/assign-doctor/{doctorId}")
        public ResponseEntity<TriageResponse> assignDoctor(
                        @PathVariable Long visitId,
                        @PathVariable Long doctorId) {

                return ResponseEntity.ok(
                                doctorService.assignDoctor(
                                                visitId,
                                                doctorId));
        }

        // =========================================================
        // START CONSULTATION
        // =========================================================

        @PatchMapping("/visits/{visitId}/start-consultation")
        public ResponseEntity<TriageResponse> startConsultation(
                        @PathVariable Long visitId) {

                return ResponseEntity.ok(
                                doctorService.startConsultation(
                                                visitId));
        }

        // =========================================================
        // RECORD DIAGNOSIS
        // =========================================================

        @PatchMapping("/visits/{visitId}/diagnose")
        public ResponseEntity<TriageResponse> diagnosePatient(
                        @PathVariable Long visitId,
                        @Valid @RequestBody DiagnosisRequest request) {

                return ResponseEntity.ok(
                                doctorService.diagnosePatient(
                                                visitId,
                                                request));
        }

        // =========================================================
        // COMPLETE TREATMENT
        // =========================================================

        @PatchMapping("/visits/{visitId}/complete-treatment")
        public ResponseEntity<TriageResponse> completeTreatment(
                        @PathVariable Long visitId) {

                return ResponseEntity.ok(
                                doctorService.completeTreatment(visitId));
        }

        // =========================================================
        // CLOSE VISIT
        // =========================================================

        @PatchMapping("/visits/{visitId}/close")
        public ResponseEntity<TriageResponse> closeVisit(
                        @PathVariable Long visitId) {

                return ResponseEntity.ok(
                                doctorService.closeVisit(visitId));
        }
}