package com.healthcare.healthcare_system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.healthcare.healthcare_system.dto.PatientRequest;
import com.healthcare.healthcare_system.dto.PatientResponse;
import com.healthcare.healthcare_system.service.PatientService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(
            PatientService patientService) {

        this.patientService = patientService;
    }

    @PostMapping
    public ResponseEntity<PatientResponse> registerPatient(
            @Valid @RequestBody PatientRequest request) {

        PatientResponse patient =
                patientService.registerPatient(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(patient);
    }

    @GetMapping
    public ResponseEntity<List<PatientResponse>>
            getAllPatients() {

        return ResponseEntity.ok(
                patientService.getAllPatients()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<PatientResponse>
            getPatientById(@PathVariable Long id) {

        return ResponseEntity.ok(
                patientService.getPatientById(id)
        );
    }

    @GetMapping("/number/{patientNumber}")
    public ResponseEntity<PatientResponse>
            getPatientByNumber(
                    @PathVariable String patientNumber) {

        return ResponseEntity.ok(
                patientService.getPatientByNumber(patientNumber)
        );
    }
}