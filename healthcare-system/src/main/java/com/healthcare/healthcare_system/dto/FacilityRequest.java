package com.healthcare.healthcare_system.dto;

import com.healthcare.healthcare_system.entity.FacilityStatus;
import com.healthcare.healthcare_system.entity.FacilityType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FacilityRequest {

    @NotBlank(message = "Facility code is required")
    private String facilityCode;

    @NotBlank(message = "Facility name is required")
    private String facilityName;

    @NotNull(message = "Facility type is required")
    private FacilityType facilityType;

    private String address;

    @NotBlank(message = "District is required")
    private String district;

    @NotBlank(message = "State is required")
    private String state;

    private Double latitude;

    private Double longitude;

    private String phone;

    private boolean emergencyCapability;

    @NotNull(message = "Facility status is required")
    private FacilityStatus status;
}