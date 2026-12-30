package com.healthcare.healthcare_system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.healthcare.healthcare_system.dto.FacilityRequest;
import com.healthcare.healthcare_system.entity.Facility;
import com.healthcare.healthcare_system.service.FacilityService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/facilities")
public class FacilityController {

    private final FacilityService facilityService;

    public FacilityController(FacilityService facilityService) {
        this.facilityService = facilityService;
    }

    @PostMapping
    public ResponseEntity<Facility> createFacility(
            @Valid @RequestBody FacilityRequest request) {

        Facility savedFacility =
                facilityService.createFacility(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedFacility);
    }

    @GetMapping
    public ResponseEntity<List<Facility>> getAllFacilities() {

        return ResponseEntity.ok(
                facilityService.getAllFacilities()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Facility> getFacilityById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                facilityService.getFacilityById(id)
        );
    }
}