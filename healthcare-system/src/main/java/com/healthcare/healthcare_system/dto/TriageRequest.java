package com.healthcare.healthcare_system.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TriageRequest {

    // =========================================================
    // PATIENT / FACILITY
    // =========================================================

    @NotNull(message = "Patient ID is required")
    private Long patientId;

    @NotNull(message = "Facility ID is required")
    private Long facilityId;


    // =========================================================
    // GENERAL SYMPTOM DESCRIPTION
    // =========================================================

    @NotBlank(message = "Symptoms are required")
    private String symptoms;


    // =========================================================
    // VITAL SIGNS
    // =========================================================

    @NotNull(message = "Temperature is required")
    @DecimalMin(
        value = "30.0",
        message = "Temperature is too low"
    )
    @DecimalMax(
        value = "45.0",
        message = "Temperature is too high"
    )
    private Double temperature;


    @NotNull(message = "Systolic BP is required")
    @Min(
        value = 50,
        message = "Systolic BP is too low"
    )
    @Max(
        value = 250,
        message = "Systolic BP is too high"
    )
    private Integer systolicBp;


    @NotNull(message = "Diastolic BP is required")
    @Min(
        value = 30,
        message = "Diastolic BP is too low"
    )
    @Max(
        value = 150,
        message = "Diastolic BP is too high"
    )
    private Integer diastolicBp;


    @NotNull(message = "Heart rate is required")
    @Min(
        value = 20,
        message = "Heart rate is too low"
    )
    @Max(
        value = 250,
        message = "Heart rate is too high"
    )
    private Integer heartRate;


    @NotNull(message = "Respiratory rate is required")
    @Min(
        value = 5,
        message = "Respiratory rate is too low"
    )
    @Max(
        value = 80,
        message = "Respiratory rate is too high"
    )
    private Integer respiratoryRate;


    @NotNull(message = "Oxygen saturation is required")
    @DecimalMin(
        value = "0.0",
        message = "Oxygen saturation cannot be below 0"
    )
    @DecimalMax(
        value = "100.0",
        message = "Oxygen saturation cannot exceed 100"
    )
    private Double oxygenSaturation;


    // =========================================================
    // OPTIONAL BODY MEASUREMENTS
    // =========================================================

    @DecimalMin(
        value = "0.1",
        message = "Weight must be greater than 0"
    )
    private Double weight;


    @DecimalMin(
        value = "1.0",
        message = "Height must be greater than 0"
    )
    private Double height;


    // =========================================================
    // STRUCTURED ML SYMPTOMS
    //
    // 0 = symptom absent
    // 1 = symptom present
    // =========================================================

    @Min(value = 0, message = "Fever must be 0 or 1")
    @Max(value = 1, message = "Fever must be 0 or 1")
    private int fever;


    @Min(value = 0, message = "Cough must be 0 or 1")
    @Max(value = 1, message = "Cough must be 0 or 1")
    private int cough;


    @Min(value = 0, message = "Headache must be 0 or 1")
    @Max(value = 1, message = "Headache must be 0 or 1")
    private int headache;


    @Min(value = 0, message = "Fatigue must be 0 or 1")
    @Max(value = 1, message = "Fatigue must be 0 or 1")
    private int fatigue;


    @Min(
        value = 0,
        message = "Breathlessness must be 0 or 1"
    )
    @Max(
        value = 1,
        message = "Breathlessness must be 0 or 1"
    )
    private int breathlessness;


    @Min(
        value = 0,
        message = "Chest pain must be 0 or 1"
    )
    @Max(
        value = 1,
        message = "Chest pain must be 0 or 1"
    )
    private int chestPain;


    @Min(value = 0, message = "Vomiting must be 0 or 1")
    @Max(value = 1, message = "Vomiting must be 0 or 1")
    private int vomiting;


    @Min(value = 0, message = "Diarrhea must be 0 or 1")
    @Max(value = 1, message = "Diarrhea must be 0 or 1")
    private int diarrhea;


    @Min(value = 0, message = "Dizziness must be 0 or 1")
    @Max(value = 1, message = "Dizziness must be 0 or 1")
    private int dizziness;


    @Min(
        value = 0,
        message = "Sore throat must be 0 or 1"
    )
    @Max(
        value = 1,
        message = "Sore throat must be 0 or 1"
    )
    private int soreThroat;


    @Min(value = 0, message = "Body pain must be 0 or 1")
    @Max(value = 1, message = "Body pain must be 0 or 1")
    private int bodyPain;


    // =========================================================
    // NOTES
    // =========================================================

    private String notes;


    // =========================================================
    // GETTERS / SETTERS
    // =========================================================

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }


    public Long getFacilityId() {
        return facilityId;
    }

    public void setFacilityId(Long facilityId) {
        this.facilityId = facilityId;
    }


    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }


    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }


    public Integer getSystolicBp() {
        return systolicBp;
    }

    public void setSystolicBp(Integer systolicBp) {
        this.systolicBp = systolicBp;
    }


    public Integer getDiastolicBp() {
        return diastolicBp;
    }

    public void setDiastolicBp(Integer diastolicBp) {
        this.diastolicBp = diastolicBp;
    }


    public Integer getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(Integer heartRate) {
        this.heartRate = heartRate;
    }


    public Integer getRespiratoryRate() {
        return respiratoryRate;
    }

    public void setRespiratoryRate(Integer respiratoryRate) {
        this.respiratoryRate = respiratoryRate;
    }


    public Double getOxygenSaturation() {
        return oxygenSaturation;
    }

    public void setOxygenSaturation(
            Double oxygenSaturation) {

        this.oxygenSaturation = oxygenSaturation;
    }


    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }


    public Double getHeight() {
        return height;
    }

    public void setHeight(Double height) {
        this.height = height;
    }


    // =========================================================
    // ML SYMPTOM GETTERS / SETTERS
    // =========================================================

    public int getFever() {
        return fever;
    }

    public void setFever(int fever) {
        this.fever = fever;
    }


    public int getCough() {
        return cough;
    }

    public void setCough(int cough) {
        this.cough = cough;
    }


    public int getHeadache() {
        return headache;
    }

    public void setHeadache(int headache) {
        this.headache = headache;
    }


    public int getFatigue() {
        return fatigue;
    }

    public void setFatigue(int fatigue) {
        this.fatigue = fatigue;
    }


    public int getBreathlessness() {
        return breathlessness;
    }

    public void setBreathlessness(int breathlessness) {
        this.breathlessness = breathlessness;
    }


    public int getChestPain() {
        return chestPain;
    }

    public void setChestPain(int chestPain) {
        this.chestPain = chestPain;
    }


    public int getVomiting() {
        return vomiting;
    }

    public void setVomiting(int vomiting) {
        this.vomiting = vomiting;
    }


    public int getDiarrhea() {
        return diarrhea;
    }

    public void setDiarrhea(int diarrhea) {
        this.diarrhea = diarrhea;
    }


    public int getDizziness() {
        return dizziness;
    }

    public void setDizziness(int dizziness) {
        this.dizziness = dizziness;
    }


    public int getSoreThroat() {
        return soreThroat;
    }

    public void setSoreThroat(int soreThroat) {
        this.soreThroat = soreThroat;
    }


    public int getBodyPain() {
        return bodyPain;
    }

    public void setBodyPain(int bodyPain) {
        this.bodyPain = bodyPain;
    }


    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}