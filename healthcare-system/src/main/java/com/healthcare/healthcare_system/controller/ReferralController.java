package com.healthcare.healthcare_system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.healthcare.healthcare_system.dto.ReferralRequest;
import com.healthcare.healthcare_system.dto.ReferralResponse;
import com.healthcare.healthcare_system.service.ReferralService;
import com.healthcare.healthcare_system.dto.ReferralRejectRequest;
import jakarta.validation.Valid;
import com.healthcare.healthcare_system.dto.ReferralCancelRequest;

@RestController
@RequestMapping("/api/referrals")
public class ReferralController {

        private final ReferralService referralService;

        public ReferralController(
                        ReferralService referralService) {

                this.referralService = referralService;
        }

        // =========================================================
        // CREATE REFERRAL
        // =========================================================

        @PostMapping
        public ResponseEntity<ReferralResponse> createReferral(
                        @Valid @RequestBody ReferralRequest request) {

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(
                                                referralService.createReferral(
                                                                request));
        }

        // =========================================================
        // ACCEPT REFERRAL
        // =========================================================

        @PatchMapping("/{referralId}/accept")
        public ResponseEntity<ReferralResponse> acceptReferral(
                        @PathVariable Long referralId,
                        @RequestParam Long doctorId) {

                return ResponseEntity.ok(
                                referralService.acceptReferral(
                                                referralId,
                                                doctorId));
        }

        // =========================================================
        // REJECT REFERRAL
        // =========================================================

        @PatchMapping("/{referralId}/reject")
        public ResponseEntity<ReferralResponse> rejectReferral(
                        @PathVariable Long referralId,
                        @Valid @RequestBody ReferralRejectRequest request) {

                return ResponseEntity.ok(
                                referralService.rejectReferral(
                                                referralId,
                                                request));
        }

        // =========================================================
        // CANCEL REFERRAL
        // =========================================================

        @PatchMapping("/{referralId}/cancel")
        public ResponseEntity<ReferralResponse> cancelReferral(
                        @PathVariable Long referralId,
                        @Valid @RequestBody ReferralCancelRequest request) {

                return ResponseEntity.ok(
                                referralService.cancelReferral(
                                                referralId,
                                                request));
        }

        // =========================================================
        // MARK REFERRAL AS IN TRANSIT
        // =========================================================

        @PatchMapping("/{referralId}/in-transit")
        public ResponseEntity<ReferralResponse> markInTransit(
                        @PathVariable Long referralId) {

                return ResponseEntity.ok(
                                referralService.markInTransit(
                                                referralId));
        }

        // =========================================================
        // MARK PATIENT AS ARRIVED
        // =========================================================

        @PatchMapping("/{referralId}/arrived")
        public ResponseEntity<ReferralResponse> markArrived(
                        @PathVariable Long referralId) {

                return ResponseEntity.ok(
                                referralService.markArrived(
                                                referralId));
        }

        // =========================================================
        // COMPLETE REFERRAL
        // =========================================================

        @PatchMapping("/{referralId}/complete")
        public ResponseEntity<ReferralResponse> completeReferral(
                        @PathVariable Long referralId) {

                return ResponseEntity.ok(
                                referralService.completeReferral(
                                                referralId));
        }

        // =========================================================
        // GET ALL REFERRALS
        // =========================================================

        @GetMapping
        public ResponseEntity<List<ReferralResponse>> getAllReferrals() {

                return ResponseEntity.ok(
                                referralService.getAllReferrals());
        }

        // =========================================================
        // GET REFERRAL BY ID
        // =========================================================

        @GetMapping("/{id}")
        public ResponseEntity<ReferralResponse> getReferralById(
                        @PathVariable Long id) {

                return ResponseEntity.ok(
                                referralService.getReferralById(id));
        }

        // =========================================================
        // GET REFERRAL BY NUMBER
        // =========================================================

        @GetMapping("/number/{referralNumber}")
        public ResponseEntity<ReferralResponse> getReferralByNumber(
                        @PathVariable String referralNumber) {

                return ResponseEntity.ok(
                                referralService.getReferralByNumber(
                                                referralNumber));
        }

        // =========================================================
        // PATIENT REFERRAL HISTORY
        // =========================================================

        @GetMapping("/patient/{patientId}")
        public ResponseEntity<List<ReferralResponse>> getPatientReferrals(
                        @PathVariable Long patientId) {

                return ResponseEntity.ok(
                                referralService.getPatientReferrals(
                                                patientId));
        }

        // =========================================================
        // PENDING REFERRALS FOR FACILITY
        // =========================================================

        @GetMapping("/pending/facility/{facilityId}")
        public ResponseEntity<List<ReferralResponse>> getPendingReferralsForFacility(
                        @PathVariable Long facilityId) {

                return ResponseEntity.ok(
                                referralService
                                                .getPendingReferralsForFacility(
                                                                facilityId));
        }
}