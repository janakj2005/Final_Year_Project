package com.healthcare.healthcare_system.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PrescriptionItemRequest {

    @NotNull(message = "Visit ID is required")
    private Long visitId;

    @NotNull(message = "Medicine ID is required")
    private Long medicineId;

    @NotBlank(message = "Dosage is required")
    @Size(max = 200)
    private String dosage;

    @Size(max = 100)
    private String frequency;

    @Min(
        value = 1,
        message = "Duration must be at least 1 day"
    )
    private Integer durationDays;

    @NotNull(message = "Prescribed quantity is required")
    @Min(
        value = 1,
        message = "Prescribed quantity must be at least 1"
    )
    private Integer quantityPrescribed;

    @Size(max = 1000)
    private String instructions;

    public PrescriptionItemRequest() {
    }

    public Long getVisitId() {
        return visitId;
    }

    public void setVisitId(Long visitId) {
        this.visitId = visitId;
    }

    public Long getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(Long medicineId) {
        this.medicineId = medicineId;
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

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public Integer getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(Integer durationDays) {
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
}