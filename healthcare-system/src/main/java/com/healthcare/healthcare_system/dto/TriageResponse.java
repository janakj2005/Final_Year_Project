package com.healthcare.healthcare_system.dto;

import java.time.LocalDateTime;

import com.healthcare.healthcare_system.entity.VisitStatus;

public class TriageResponse {

    private Long id;
    private String visitNumber;

    private Long patientId;
    private String patientNumber;
    private String patientName;

    private Long facilityId;
    private String facilityName;

    private String symptoms;

    private Double temperature;
    private Integer systolicBp;
    private Integer diastolicBp;
    private Integer heartRate;
    private Integer respiratoryRate;
    private Double oxygenSaturation;
    private Double weight;
    private Double height;

    private String notes;

    private LocalDateTime visitTime;

    private VisitStatus status;

    // =========================================================
    // ML RISK RESULT
    // =========================================================

    private String predictedRiskLevel;

    private Double riskConfidence;

    // =========================================================
    // TOP-3 ML PREDICTIONS
    // =========================================================

    private String prediction1;
    private Double prediction1Probability;

    private String prediction2;
    private Double prediction2Probability;

    private String prediction3;
    private Double prediction3Probability;

    private LocalDateTime mlPredictionTime;

    // =========================================================
    // DOCTOR DIAGNOSIS
    // =========================================================

    private String finalDiagnosis;
    private String doctorNotes;
    private String treatmentPlan;
    private String prescription;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public TriageResponse() {
    }

    public TriageResponse(
            Long id,
            String visitNumber,
            Long patientId,
            String patientNumber,
            String patientName,
            Long facilityId,
            String facilityName,
            String symptoms,
            Double temperature,
            Integer systolicBp,
            Integer diastolicBp,
            Integer heartRate,
            Integer respiratoryRate,
            Double oxygenSaturation,
            Double weight,
            Double height,
            String notes,
            LocalDateTime visitTime,
            VisitStatus status,
            String predictedRiskLevel,
            Double riskConfidence,
            String prediction1,
            Double prediction1Probability,
            String prediction2,
            Double prediction2Probability,
            String prediction3,
            Double prediction3Probability,
            LocalDateTime mlPredictionTime,
            String finalDiagnosis,
            String doctorNotes,
            String treatmentPlan,
            String prescription) {

        this.id = id;
        this.visitNumber = visitNumber;

        this.patientId = patientId;
        this.patientNumber = patientNumber;
        this.patientName = patientName;

        this.facilityId = facilityId;
        this.facilityName = facilityName;

        this.symptoms = symptoms;

        this.temperature = temperature;
        this.systolicBp = systolicBp;
        this.diastolicBp = diastolicBp;
        this.heartRate = heartRate;
        this.respiratoryRate = respiratoryRate;
        this.oxygenSaturation = oxygenSaturation;
        this.weight = weight;
        this.height = height;

        this.notes = notes;

        this.visitTime = visitTime;
        this.status = status;

        this.predictedRiskLevel = predictedRiskLevel;
        this.riskConfidence = riskConfidence;

        this.prediction1 = prediction1;
        this.prediction1Probability = prediction1Probability;

        this.prediction2 = prediction2;
        this.prediction2Probability = prediction2Probability;

        this.prediction3 = prediction3;
        this.prediction3Probability = prediction3Probability;

        this.mlPredictionTime = mlPredictionTime;

        this.finalDiagnosis = finalDiagnosis;
        this.doctorNotes = doctorNotes;
        this.treatmentPlan = treatmentPlan;
        this.prescription = prescription;
    }

    // =========================================================
    // GETTERS
    // =========================================================

    public Long getId() {
        return id;
    }

    public String getVisitNumber() {
        return visitNumber;
    }

    public Long getPatientId() {
        return patientId;
    }

    public String getPatientNumber() {
        return patientNumber;
    }

    public String getPatientName() {
        return patientName;
    }

    public Long getFacilityId() {
        return facilityId;
    }

    public String getFacilityName() {
        return facilityName;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public Double getTemperature() {
        return temperature;
    }

    public Integer getSystolicBp() {
        return systolicBp;
    }

    public Integer getDiastolicBp() {
        return diastolicBp;
    }

    public Integer getHeartRate() {
        return heartRate;
    }

    public Integer getRespiratoryRate() {
        return respiratoryRate;
    }

    public Double getOxygenSaturation() {
        return oxygenSaturation;
    }

    public Double getWeight() {
        return weight;
    }

    public Double getHeight() {
        return height;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getVisitTime() {
        return visitTime;
    }

    public VisitStatus getStatus() {
        return status;
    }

    // =========================================================
    // ML GETTERS
    // =========================================================

    public String getPredictedRiskLevel() {
        return predictedRiskLevel;
    }

    public Double getRiskConfidence() {
        return riskConfidence;
    }

    public String getPrediction1() {
        return prediction1;
    }

    public Double getPrediction1Probability() {
        return prediction1Probability;
    }

    public String getPrediction2() {
        return prediction2;
    }

    public Double getPrediction2Probability() {
        return prediction2Probability;
    }

    public String getPrediction3() {
        return prediction3;
    }

    public Double getPrediction3Probability() {
        return prediction3Probability;
    }

    public LocalDateTime getMlPredictionTime() {
        return mlPredictionTime;
    }

    // =========================================================
    // DOCTOR DIAGNOSIS GETTERS
    // =========================================================

    public String getFinalDiagnosis() {
        return finalDiagnosis;
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }

    public String getTreatmentPlan() {
        return treatmentPlan;
    }

    public String getPrescription() {
        return prescription;
    }
}