package com.healthcare.healthcare_system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.healthcare.healthcare_system.dto.StaffMonitoringResponse;
import com.healthcare.healthcare_system.dto.StaffRequest;
import com.healthcare.healthcare_system.entity.Staff;
import com.healthcare.healthcare_system.service.StaffService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/staff")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @PostMapping
    public ResponseEntity<Staff> createStaff(
            @Valid @RequestBody StaffRequest request) {

        Staff staff = staffService.createStaff(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(staff);
    }

    @GetMapping
    public ResponseEntity<List<Staff>> getAllStaff() {

        return ResponseEntity.ok(
                staffService.getAllStaff());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Staff> getStaffById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                staffService.getStaffById(id));
    }

    // =========================================================
    // STAFF MONITORING
    // =========================================================

    @GetMapping("/monitoring/{facilityId}")
    public ResponseEntity<StaffMonitoringResponse> getStaffMonitoring(
            @PathVariable Long facilityId) {

        return ResponseEntity.ok(
                staffService.getStaffMonitoring(facilityId));
    }
}