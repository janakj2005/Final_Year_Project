package com.healthcare.healthcare_system.dto;

import java.time.LocalDateTime;

public class MedicineAdministrationResponse {

    private Long administrationId;

    private Long visitId;
    private String visitNumber;

    private Long patientId;
    private String patientNumber;
    private String patientName;

    private Long facilityId;
    private String facilityName;

    private Long inventoryId;

    private Long medicineId;
    private String medicineCode;
    private String medicineName;
    private String strength;
    private String dosageForm;

    private String batchNumber;

    private Integer quantity;

    private String dosage;
    private String instructions;

    private LocalDateTime administeredAt;

    private Long prescriptionItemId;

    public Long getPrescriptionItemId() {
        return prescriptionItemId;
    }

    public void setPrescriptionItemId(
            Long prescriptionItemId) {

        this.prescriptionItemId = prescriptionItemId;
    }

    public MedicineAdministrationResponse() {
    }

    public Long getAdministrationId() {
        return administrationId;
    }

    public void setAdministrationId(
            Long administrationId) {

        this.administrationId = administrationId;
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

    public Long getFacilityId() {
        return facilityId;
    }

    public void setFacilityId(Long facilityId) {
        this.facilityId = facilityId;
    }

    public String getFacilityName() {
        return facilityName;
    }

    public void setFacilityName(
            String facilityName) {

        this.facilityName = facilityName;
    }

    public Long getInventoryId() {
        return inventoryId;
    }

    public void setInventoryId(
            Long inventoryId) {

        this.inventoryId = inventoryId;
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

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(
            String batchNumber) {

        this.batchNumber = batchNumber;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(
            Integer quantity) {

        this.quantity = quantity;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(
            String dosage) {

        this.dosage = dosage;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(
            String instructions) {

        this.instructions = instructions;
    }

    public LocalDateTime getAdministeredAt() {
        return administeredAt;
    }

    public void setAdministeredAt(
            LocalDateTime administeredAt) {

        this.administeredAt = administeredAt;
    }
}