package com.healthcare.healthcare_system.dto;

import java.time.LocalDateTime;

public class PrescriptionItemResponse {

    private Long prescriptionItemId;

    private Long visitId;
    private String visitNumber;

    private Long patientId;
    private String patientNumber;
    private String patientName;

    private Long medicineId;
    private String medicineCode;
    private String medicineName;
    private String strength;
    private String dosageForm;

    private String dosage;
    private String frequency;
    private Integer durationDays;
    private Integer quantityPrescribed;
    private String instructions;

    private LocalDateTime prescribedAt;

    private Long quantityDispensed;

    private Long quantityRemaining;

    private String dispensingStatus;

    public Long getQuantityDispensed() {
        return quantityDispensed;
    }

    public void setQuantityDispensed(
            Long quantityDispensed) {

        this.quantityDispensed = quantityDispensed;
    }

    public Long getQuantityRemaining() {
        return quantityRemaining;
    }

    public void setQuantityRemaining(
            Long quantityRemaining) {

        this.quantityRemaining = quantityRemaining;
    }

    public String getDispensingStatus() {
        return dispensingStatus;
    }

    public void setDispensingStatus(
            String dispensingStatus) {

        this.dispensingStatus = dispensingStatus;
    }

    public PrescriptionItemResponse() {
    }

    public Long getPrescriptionItemId() {
        return prescriptionItemId;
    }

    public void setPrescriptionItemId(
            Long prescriptionItemId) {

        this.prescriptionItemId = prescriptionItemId;
    }

    public Long getVisitId() {
        return visitId;
    }

    public void setVisitId(Long visitId) {
        this.visitId = visitId;
    }

    public String getVisitNumber() {
        return visitNumber;
    }

    public void setVisitNumber(
            String visitNumber) {

        this.visitNumber = visitNumber;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientNumber() {
        return patientNumber;
    }

    public void setPatientNumber(
            String patientNumber) {

        this.patientNumber = patientNumber;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(
            String patientName) {

        this.patientName = patientName;
    }

    public Long getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(
            Long medicineId) {

        this.medicineId = medicineId;
    }

    public String getMedicineCode() {
        return medicineCode;
    }

    public void setMedicineCode(
            String medicineCode) {

        this.medicineCode = medicineCode;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(
            String medicineName) {

        this.medicineName = medicineName;
    }

    public String getStrength() {
        return strength;
    }

    public void setStrength(
            String strength) {

        this.strength = strength;
    }

    public String getDosageForm() {
        return dosageForm;
    }

    public void setDosageForm(
            String dosageForm) {

        this.dosageForm = dosageForm;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(
            String frequency) {

        this.frequency = frequency;
    }

    public Integer getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(
            Integer durationDays) {

        this.durationDays = durationDays;
    }

    public Integer getQuantityPrescribed() {
        return quantityPrescribed;
    }

    public void setQuantityPrescribed(
            Integer quantityPrescribed) {

        this.quantityPrescribed = quantityPrescribed;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(
            String instructions) {

        this.instructions = instructions;
    }

    public LocalDateTime getPrescribedAt() {
        return prescribedAt;
    }

    public void setPrescribedAt(
            LocalDateTime prescribedAt) {

        this.prescribedAt = prescribedAt;
    }
}