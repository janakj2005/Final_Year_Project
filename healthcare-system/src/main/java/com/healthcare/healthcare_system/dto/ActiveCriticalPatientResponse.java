package com.healthcare.healthcare_system.dto;

import java.time.LocalDateTime;

import com.healthcare.healthcare_system.entity.VisitStatus;

public class ActiveCriticalPatientResponse {

    private Long visitId;
    private String visitNumber;

    private Long patientId;
    private String patientNumber;
    private String patientName;

    private String riskLevel;
    private Double riskConfidence;

    private VisitStatus status;

    private LocalDateTime visitTime;
    private LocalDateTime waitingForDoctorAt;

    public ActiveCriticalPatientResponse() {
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

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(
            String riskLevel) {

        this.riskLevel = riskLevel;
    }

    public Double getRiskConfidence() {
        return riskConfidence;
    }

    public void setRiskConfidence(
            Double riskConfidence) {

        this.riskConfidence = riskConfidence;
    }

    public VisitStatus getStatus() {
        return status;
    }

    public void setStatus(
            VisitStatus status) {

        this.status = status;
    }

    public LocalDateTime getVisitTime() {
        return visitTime;
    }

    public void setVisitTime(
            LocalDateTime visitTime) {

        this.visitTime = visitTime;
    }

    public LocalDateTime getWaitingForDoctorAt() {
        return waitingForDoctorAt;
    }

    public void setWaitingForDoctorAt(
            LocalDateTime waitingForDoctorAt) {

        this.waitingForDoctorAt =
                waitingForDoctorAt;
    }
}