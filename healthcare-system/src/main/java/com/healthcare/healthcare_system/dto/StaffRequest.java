package com.healthcare.healthcare_system.dto;

import com.healthcare.healthcare_system.entity.Specialization;
import com.healthcare.healthcare_system.entity.StaffStatus;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StaffRequest {

    @NotBlank(message = "Employee code is required")
    private String employeeCode;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @Email(message = "Invalid email format")
    private String email;

    private String phone;

    private String department;

    @NotNull(message = "Specialization is required")
    private Specialization specialization;

    @NotNull(message = "Staff status is required")
    private StaffStatus status;

    @NotNull(message = "Facility ID is required")
    private Long facilityId;
}