package com.healthcare.healthcare_system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "facilities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Facility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "facility_code", nullable = false, unique = true)
    private String facilityCode;

    @Column(name = "facility_name", nullable = false)
    private String facilityName;

    @Enumerated(EnumType.STRING)
    @Column(name = "facility_type", nullable = false)
    private FacilityType facilityType;

    private String address;

    private String district;

    private String state;

    private Double latitude;

    private Double longitude;

    private String phone;

    @Column(name = "emergency_capability", nullable = false)
    private boolean emergencyCapability;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FacilityStatus status;
}