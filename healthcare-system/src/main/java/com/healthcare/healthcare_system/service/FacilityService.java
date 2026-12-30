package com.healthcare.healthcare_system.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.healthcare.healthcare_system.dto.FacilityRequest;
import com.healthcare.healthcare_system.entity.Facility;
import com.healthcare.healthcare_system.exception.DuplicateResourceException;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.FacilityRepository;

@Service
public class FacilityService {

    private final FacilityRepository facilityRepository;

    public FacilityService(FacilityRepository facilityRepository) {
        this.facilityRepository = facilityRepository;
    }

    public Facility createFacility(FacilityRequest request) {

        if (facilityRepository.existsByFacilityCode(request.getFacilityCode())) {
            throw new DuplicateResourceException(
                    "Facility code already exists: " + request.getFacilityCode()
            );
        }

        Facility facility = new Facility();

        facility.setFacilityCode(request.getFacilityCode());
        facility.setFacilityName(request.getFacilityName());
        facility.setFacilityType(request.getFacilityType());
        facility.setAddress(request.getAddress());
        facility.setDistrict(request.getDistrict());
        facility.setState(request.getState());
        facility.setLatitude(request.getLatitude());
        facility.setLongitude(request.getLongitude());
        facility.setPhone(request.getPhone());
        facility.setEmergencyCapability(request.isEmergencyCapability());
        facility.setStatus(request.getStatus());

        return facilityRepository.save(facility);
    }

    public List<Facility> getAllFacilities() {
        return facilityRepository.findAll();
    }

    public Facility getFacilityById(Long id) {

        return facilityRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Facility not found with id: " + id
                        )
                );
    }
}