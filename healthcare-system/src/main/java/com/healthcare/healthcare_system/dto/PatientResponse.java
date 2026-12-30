package com.healthcare.healthcare_system.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.healthcare.healthcare_system.entity.BloodGroup;
import com.healthcare.healthcare_system.entity.Gender;
import com.healthcare.healthcare_system.entity.PatientStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PatientResponse {

    private Long id;

    private String patientNumber;

    private String fullName;

    private LocalDate dateOfBirth;

    private Gender gender;

    private String phone;

    private String address;

    private BloodGroup bloodGroup;

    private String medicalHistory;

    private String existingDiseases;

    private String allergies;


    // =========================================================
    // STRUCTURED MEDICAL CONDITIONS
    // =========================================================

    private boolean diabetes;

    private boolean hypertension;

    private boolean asthma;

    private boolean heartDisease;


    // =========================================================
    // OTHER INFORMATION
    // =========================================================

    private String emergencyContact;

    private Long facilityId;

    private String facilityName;

    private LocalDateTime registeredAt;

    private PatientStatus status;
}