package com.healthcare.healthcare_system.dto;

import java.time.LocalDateTime;

public class RecentTreatmentResponse {

    private Long visitId;
    private String visitNumber;

    private Long patientId;
    private String patientNumber;
    private String patientName;

    private Long doctorId;
    private String doctorName;

    private String riskLevel;
    private String finalDiagnosis;

    private LocalDateTime treatmentCompletedAt;

    public RecentTreatmentResponse() {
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

    public void setVisitNumber(String visitNumber) {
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

    public void setPatientNumber(String patientNumber) {
        this.patientNumber = patientNumber;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getFinalDiagnosis() {
        return finalDiagnosis;
    }

    public void setFinalDiagnosis(String finalDiagnosis) {
        this.finalDiagnosis = finalDiagnosis;
    }

    public LocalDateTime getTreatmentCompletedAt() {
        return treatmentCompletedAt;
    }

    public void setTreatmentCompletedAt(
            LocalDateTime treatmentCompletedAt) {

        this.treatmentCompletedAt =
                treatmentCompletedAt;
    }
}