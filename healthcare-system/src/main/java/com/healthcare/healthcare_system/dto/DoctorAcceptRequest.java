package com.healthcare.healthcare_system.dto;

import jakarta.validation.constraints.NotNull;

public class DoctorAcceptRequest {

    @NotNull(message = "Doctor ID is required")
    private Long doctorId;

    public DoctorAcceptRequest() {
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }
}