package com.healthcare.healthcare_system.dto;

import java.time.LocalDateTime;

import com.healthcare.healthcare_system.entity.ReferralStatus;
import com.healthcare.healthcare_system.entity.RiskLevel;

public class ReferralResponse {

    private Long id;
    private String referralNumber;

    private Long visitId;
    private String visitNumber;

    private Long patientId;
    private String patientNumber;
    private String patientName;

    private Long sourceFacilityId;
    private String sourceFacilityName;

    private Long destinationFacilityId;
    private String destinationFacilityName;

    private Long referringDoctorId;
    private String referringDoctorName;

    private Long receivingDoctorId;
    private String receivingDoctorName;

    private String referralReason;
    private String clinicalSummary;

    private RiskLevel riskLevel;
    private ReferralStatus status;

    private LocalDateTime referredAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime inTransitAt;
    private LocalDateTime arrivedAt;
    private LocalDateTime completedAt;

    private String rejectionReason;

    private LocalDateTime rejectedAt;

    private String cancellationReason;

    private LocalDateTime cancelledAt;

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(
            String cancellationReason) {

        this.cancellationReason = cancellationReason;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(
            LocalDateTime cancelledAt) {

        this.cancelledAt = cancelledAt;
    }

    public ReferralResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReferralNumber() {
        return referralNumber;
    }

    public void setReferralNumber(String referralNumber) {
        this.referralNumber = referralNumber;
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

    public Long getSourceFacilityId() {
        return sourceFacilityId;
    }

    public void setSourceFacilityId(Long sourceFacilityId) {
        this.sourceFacilityId = sourceFacilityId;
    }

    public String getSourceFacilityName() {
        return sourceFacilityName;
    }

    public void setSourceFacilityName(String sourceFacilityName) {
        this.sourceFacilityName = sourceFacilityName;
    }

    public Long getDestinationFacilityId() {
        return destinationFacilityId;
    }

    public void setDestinationFacilityId(
            Long destinationFacilityId) {
        this.destinationFacilityId = destinationFacilityId;
    }

    public String getDestinationFacilityName() {
        return destinationFacilityName;
    }

    public void setDestinationFacilityName(
            String destinationFacilityName) {
        this.destinationFacilityName = destinationFacilityName;
    }

    public Long getReferringDoctorId() {
        return referringDoctorId;
    }

    public void setReferringDoctorId(Long referringDoctorId) {
        this.referringDoctorId = referringDoctorId;
    }

    public String getReferringDoctorName() {
        return referringDoctorName;
    }

    public void setReferringDoctorName(
            String referringDoctorName) {
        this.referringDoctorName = referringDoctorName;
    }

    public Long getReceivingDoctorId() {
        return receivingDoctorId;
    }

    public void setReceivingDoctorId(Long receivingDoctorId) {
        this.receivingDoctorId = receivingDoctorId;
    }

    public String getReceivingDoctorName() {
        return receivingDoctorName;
    }

    public void setReceivingDoctorName(
            String receivingDoctorName) {
        this.receivingDoctorName = receivingDoctorName;
    }

    public String getReferralReason() {
        return referralReason;
    }

    public void setReferralReason(String referralReason) {
        this.referralReason = referralReason;
    }

    public String getClinicalSummary() {
        return clinicalSummary;
    }

    public void setClinicalSummary(String clinicalSummary) {
        this.clinicalSummary = clinicalSummary;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }

    public ReferralStatus getStatus() {
        return status;
    }

    public void setStatus(ReferralStatus status) {
        this.status = status;
    }

    public LocalDateTime getReferredAt() {
        return referredAt;
    }

    public void setReferredAt(LocalDateTime referredAt) {
        this.referredAt = referredAt;
    }

    public LocalDateTime getAcceptedAt() {
        return acceptedAt;
    }

    public void setAcceptedAt(LocalDateTime acceptedAt) {
        this.acceptedAt = acceptedAt;
    }

    public LocalDateTime getInTransitAt() {
        return inTransitAt;
    }

    public void setInTransitAt(LocalDateTime inTransitAt) {
        this.inTransitAt = inTransitAt;
    }

    public LocalDateTime getArrivedAt() {
        return arrivedAt;
    }

    public void setArrivedAt(LocalDateTime arrivedAt) {
        this.arrivedAt = arrivedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public LocalDateTime getRejectedAt() {
        return rejectedAt;
    }

    public void setRejectedAt(LocalDateTime rejectedAt) {
        this.rejectedAt = rejectedAt;
    }
}