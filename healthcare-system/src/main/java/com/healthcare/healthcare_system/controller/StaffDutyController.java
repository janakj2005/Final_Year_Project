package com.healthcare.healthcare_system.controller;

import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import com.healthcare.healthcare_system.dto.StaffDutyRequest;
import com.healthcare.healthcare_system.dto.StaffDutyResponse;
import com.healthcare.healthcare_system.service.StaffDutyService;
import com.healthcare.healthcare_system.dto.StaffDutySummaryResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/staff-duties")
public class StaffDutyController {

    private final StaffDutyService dutyService;

    public StaffDutyController(
            StaffDutyService dutyService) {

        this.dutyService = dutyService;
    }

    // =========================================================
    // ASSIGN DUTY
    // =========================================================

    @PostMapping
    public ResponseEntity<StaffDutyResponse> assignDuty(
            @Valid @RequestBody StaffDutyRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(dutyService.assignDuty(request));
    }

    // =========================================================
    // GET FACILITY DUTY ROSTER
    // =========================================================

    @GetMapping("/facility/{facilityId}")
    public ResponseEntity<List<StaffDutyResponse>> getFacilityDutyRoster(
            @PathVariable Long facilityId,
            @RequestParam LocalDate date) {

        return ResponseEntity.ok(
                dutyService.getFacilityDutyRoster(
                        facilityId,
                        date));
    }

    // =========================================================
    // STAFF CHECK-IN
    // =========================================================

    @PatchMapping("/{dutyId}/check-in")
    public ResponseEntity<StaffDutyResponse> checkIn(
            @PathVariable Long dutyId) {

        return ResponseEntity.ok(
                dutyService.checkIn(dutyId));
    }

    // =========================================================
    // STAFF CHECK-OUT
    // =========================================================

    @PatchMapping("/{dutyId}/check-out")
    public ResponseEntity<StaffDutyResponse> checkOut(
            @PathVariable Long dutyId) {

        return ResponseEntity.ok(
                dutyService.checkOut(dutyId));
    }

    // =========================================================
    // GET STAFF DUTY HISTORY
    // =========================================================

    @GetMapping("/staff/{staffId}")
    public ResponseEntity<List<StaffDutyResponse>> getStaffDutyHistory(
            @PathVariable Long staffId) {

        return ResponseEntity.ok(
                dutyService.getStaffDutyHistory(staffId));
    }

    // =========================================================
    // GET CURRENTLY ON-DUTY STAFF
    // =========================================================

    @GetMapping("/facility/{facilityId}/on-duty")
    public ResponseEntity<List<StaffDutyResponse>> getOnDutyStaff(
            @PathVariable Long facilityId) {

        return ResponseEntity.ok(
                dutyService.getOnDutyStaff(facilityId));
    }

    // =========================================================
    // MARK STAFF ABSENT
    // =========================================================

    @PatchMapping("/{dutyId}/absent")
    public ResponseEntity<StaffDutyResponse> markAbsent(
            @PathVariable Long dutyId) {

        return ResponseEntity.ok(
                dutyService.markAbsent(dutyId));
    }

    // =========================================================
    // CANCEL DUTY
    // =========================================================

    @PatchMapping("/{dutyId}/cancel")
    public ResponseEntity<StaffDutyResponse> cancelDuty(
            @PathVariable Long dutyId) {

        return ResponseEntity.ok(
                dutyService.cancelDuty(dutyId));
    }

    // =========================================================
    // GET FACILITY DUTY SUMMARY
    // =========================================================

    @GetMapping("/facility/{facilityId}/summary")
    public ResponseEntity<StaffDutySummaryResponse> getDutySummary(
            @PathVariable Long facilityId,
            @RequestParam LocalDate date) {

        return ResponseEntity.ok(
                dutyService.getDutySummary(
                        facilityId,
                        date));
    }
}