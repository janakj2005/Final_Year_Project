package com.healthcare.healthcare_system.service;

import java.time.Year;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.healthcare.healthcare_system.dto.PatientRequest;
import com.healthcare.healthcare_system.dto.PatientResponse;
import com.healthcare.healthcare_system.entity.Facility;
import com.healthcare.healthcare_system.entity.Patient;
import com.healthcare.healthcare_system.entity.PatientStatus;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.FacilityRepository;
import com.healthcare.healthcare_system.repository.PatientRepository;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final FacilityRepository facilityRepository;

    public PatientService(
            PatientRepository patientRepository,
            FacilityRepository facilityRepository) {

        this.patientRepository = patientRepository;
        this.facilityRepository = facilityRepository;
    }


    // =========================================================
    // REGISTER PATIENT
    // =========================================================

    @Transactional
    public PatientResponse registerPatient(
            PatientRequest request) {

        Facility facility = facilityRepository
                .findById(request.getFacilityId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Facility not found with id: "
                                        + request.getFacilityId()
                        )
                );


        Patient patient = new Patient();


        // =====================================================
        // BASIC INFORMATION
        // =====================================================

        patient.setFullName(
                request.getFullName());

        patient.setDateOfBirth(
                request.getDateOfBirth());

        patient.setGender(
                request.getGender());

        patient.setPhone(
                request.getPhone());

        patient.setAddress(
                request.getAddress());

        patient.setBloodGroup(
                request.getBloodGroup());


        // =====================================================
        // MEDICAL INFORMATION
        // =====================================================

        patient.setMedicalHistory(
                request.getMedicalHistory());

        patient.setExistingDiseases(
                request.getExistingDiseases());

        patient.setAllergies(
                request.getAllergies());


        // =====================================================
        // STRUCTURED MEDICAL CONDITIONS FOR ML
        // =====================================================

        patient.setDiabetes(
                request.isDiabetes());

        patient.setHypertension(
                request.isHypertension());

        patient.setAsthma(
                request.isAsthma());

        patient.setHeartDisease(
                request.isHeartDisease());


        // =====================================================
        // EMERGENCY CONTACT
        // =====================================================

        patient.setEmergencyContact(
                request.getEmergencyContact());


        // =====================================================
        // FACILITY / STATUS
        // =====================================================

        patient.setFacility(facility);

        patient.setStatus(
                PatientStatus.ACTIVE);


        /*
         * Temporary unique value because patient_number
         * cannot be NULL before the database generates the ID.
         */
        patient.setPatientNumber(
                "TEMP-" + System.nanoTime()
        );


        // =====================================================
        // FIRST SAVE
        // =====================================================

        Patient savedPatient =
                patientRepository.save(patient);


        // =====================================================
        // GENERATE PATIENT NUMBER
        // =====================================================

        String patientNumber =
                String.format(
                        "PAT-%d-%06d",
                        Year.now().getValue(),
                        savedPatient.getId()
                );


        savedPatient.setPatientNumber(
                patientNumber);


        // =====================================================
        // FINAL SAVE
        // =====================================================

        savedPatient =
                patientRepository.save(savedPatient);


        return mapToResponse(savedPatient);
    }


    // =========================================================
    // GET ALL PATIENTS
    // =========================================================

    public List<PatientResponse> getAllPatients() {

        return patientRepository
                .findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // =========================================================
    // GET PATIENT BY ID
    // =========================================================

    public PatientResponse getPatientById(
            Long id) {

        Patient patient = patientRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Patient not found with id: "
                                        + id
                        )
                );

        return mapToResponse(patient);
    }


    // =========================================================
    // GET PATIENT BY NUMBER
    // =========================================================

    public PatientResponse getPatientByNumber(
            String patientNumber) {

        Patient patient = patientRepository
                .findByPatientNumber(patientNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Patient not found: "
                                        + patientNumber
                        )
                );

        return mapToResponse(patient);
    }


    // =========================================================
    // ENTITY → RESPONSE DTO
    // =========================================================

    private PatientResponse mapToResponse(
            Patient patient) {

        return new PatientResponse(

                patient.getId(),

                patient.getPatientNumber(),

                patient.getFullName(),

                patient.getDateOfBirth(),

                patient.getGender(),

                patient.getPhone(),

                patient.getAddress(),

                patient.getBloodGroup(),

                patient.getMedicalHistory(),

                patient.getExistingDiseases(),

                patient.getAllergies(),


                // Structured medical conditions

                patient.isDiabetes(),

                patient.isHypertension(),

                patient.isAsthma(),

                patient.isHeartDisease(),


                patient.getEmergencyContact(),

                patient.getFacility().getId(),

                patient.getFacility().getFacilityName(),

                patient.getRegisteredAt(),

                patient.getStatus()
        );
    }
}