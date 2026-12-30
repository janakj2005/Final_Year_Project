package com.healthcare.healthcare_system.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(
    name = "patients",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_patient_number",
            columnNames = "patient_number"
        )
    }
)
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // =========================================================
    // BASIC INFORMATION
    // =========================================================

    @Column(
        name = "patient_number",
        nullable = false,
        unique = true
    )
    private String patientNumber;

    @Column(nullable = false)
    private String fullName;

    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    private String phone;

    @Column(length = 500)
    private String address;

    @Enumerated(EnumType.STRING)
    private BloodGroup bloodGroup;


    // =========================================================
    // MEDICAL INFORMATION
    // =========================================================

    @Column(length = 1000)
    private String medicalHistory;

    @Column(length = 500)
    private String existingDiseases;

    @Column(length = 500)
    private String allergies;


    // =========================================================
    // STRUCTURED MEDICAL CONDITIONS FOR ML
    // =========================================================

    @Column(nullable = false)
    private boolean diabetes = false;

    @Column(nullable = false)
    private boolean hypertension = false;

    @Column(nullable = false)
    private boolean asthma = false;

    @Column(
        name = "heart_disease",
        nullable = false
    )
    private boolean heartDisease = false;


    // =========================================================
    // EMERGENCY CONTACT
    // =========================================================

    private String emergencyContact;


    // =========================================================
    // FACILITY
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "facility_id",
        nullable = false
    )
    private Facility facility;


    // =========================================================
    // REGISTRATION INFORMATION
    // =========================================================

    @Column(nullable = false)
    private LocalDateTime registeredAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PatientStatus status;


    // =========================================================
    // PRE PERSIST
    // =========================================================

    @PrePersist
    public void prePersist() {

        if (registeredAt == null) {
            registeredAt = LocalDateTime.now();
        }

        if (status == null) {
            status = PatientStatus.ACTIVE;
        }
    }


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public Patient() {
    }


    // =========================================================
    // GETTERS AND SETTERS
    // =========================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    public String getPatientNumber() {
        return patientNumber;
    }

    public void setPatientNumber(
            String patientNumber) {

        this.patientNumber = patientNumber;
    }


    public String getFullName() {
        return fullName;
    }

    public void setFullName(
            String fullName) {

        this.fullName = fullName;
    }


    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(
            LocalDate dateOfBirth) {

        this.dateOfBirth = dateOfBirth;
    }


    public Gender getGender() {
        return gender;
    }

    public void setGender(
            Gender gender) {

        this.gender = gender;
    }


    public String getPhone() {
        return phone;
    }

    public void setPhone(
            String phone) {

        this.phone = phone;
    }


    public String getAddress() {
        return address;
    }

    public void setAddress(
            String address) {

        this.address = address;
    }


    public BloodGroup getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(
            BloodGroup bloodGroup) {

        this.bloodGroup = bloodGroup;
    }


    public String getMedicalHistory() {
        return medicalHistory;
    }

    public void setMedicalHistory(
            String medicalHistory) {

        this.medicalHistory = medicalHistory;
    }


    public String getExistingDiseases() {
        return existingDiseases;
    }

    public void setExistingDiseases(
            String existingDiseases) {

        this.existingDiseases = existingDiseases;
    }


    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(
            String allergies) {

        this.allergies = allergies;
    }


    // =========================================================
    // ML MEDICAL CONDITION GETTERS / SETTERS
    // =========================================================

    public boolean isDiabetes() {
        return diabetes;
    }

    public void setDiabetes(
            boolean diabetes) {

        this.diabetes = diabetes;
    }


    public boolean isHypertension() {
        return hypertension;
    }

    public void setHypertension(
            boolean hypertension) {

        this.hypertension = hypertension;
    }


    public boolean isAsthma() {
        return asthma;
    }

    public void setAsthma(
            boolean asthma) {

        this.asthma = asthma;
    }


    public boolean isHeartDisease() {
        return heartDisease;
    }

    public void setHeartDisease(
            boolean heartDisease) {

        this.heartDisease = heartDisease;
    }


    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(
            String emergencyContact) {

        this.emergencyContact =
                emergencyContact;
    }


    public Facility getFacility() {
        return facility;
    }

    public void setFacility(
            Facility facility) {

        this.facility = facility;
    }


    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(
            LocalDateTime registeredAt) {

        this.registeredAt = registeredAt;
    }


    public PatientStatus getStatus() {
        return status;
    }

    public void setStatus(
            PatientStatus status) {

        this.status = status;
    }
}