package com.healthcare.healthcare_system.dto;

import java.time.LocalDate;

import com.healthcare.healthcare_system.entity.BloodGroup;
import com.healthcare.healthcare_system.entity.Gender;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PatientRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @NotNull(message = "Gender is required")
    private Gender gender;

    @Pattern(
        regexp = "^[0-9]{10}$",
        message = "Phone number must contain 10 digits"
    )
    private String phone;

    private String address;

    private BloodGroup bloodGroup;

    private String medicalHistory;

    private String existingDiseases;

    private String allergies;


    // =========================================================
    // STRUCTURED MEDICAL CONDITIONS FOR ML
    // =========================================================

    private boolean diabetes;

    private boolean hypertension;

    private boolean asthma;

    private boolean heartDisease;


    // =========================================================
    // EMERGENCY CONTACT
    // =========================================================

    @Pattern(
        regexp = "^[0-9]{10}$",
        message = "Emergency contact must contain 10 digits"
    )
    private String emergencyContact;


    // =========================================================
    // FACILITY
    // =========================================================

    @NotNull(message = "Facility ID is required")
    private Long facilityId;
}