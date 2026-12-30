package com.healthcare.healthcare_system.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "referrals", uniqueConstraints = {
        @UniqueConstraint(name = "uk_referral_number", columnNames = "referral_number")
})
public class Referral {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================================================
    // REFERRAL NUMBER
    // =========================================================

    @Column(name = "referral_number", nullable = false, unique = true)
    private String referralNumber;

    // =========================================================
    // PATIENT VISIT
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "visit_id", nullable = false)
    private PatientVisit visit;

    // =========================================================
    // PATIENT
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    // =========================================================
    // SOURCE FACILITY
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_facility_id", nullable = false)
    private Facility sourceFacility;

    // =========================================================
    // DESTINATION FACILITY
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_facility_id", nullable = false)
    private Facility destinationFacility;

    // =========================================================
    // REFERRING DOCTOR
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "referring_doctor_id", nullable = false)
    private Staff referringDoctor;

    // =========================================================
    // RECEIVING DOCTOR
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiving_doctor_id")
    private Staff receivingDoctor;

    // =========================================================
    // REFERRAL INFORMATION
    // =========================================================

    @Column(name = "referral_reason", nullable = false, length = 2000)
    private String referralReason;

    @Column(name = "clinical_summary", length = 3000)
    private String clinicalSummary;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level")
    private RiskLevel riskLevel;

    // =========================================================
    // STATUS
    // =========================================================

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReferralStatus status;

    // =========================================================
    // TIMESTAMPS
    // =========================================================

    @Column(name = "referred_at", nullable = false)
    private LocalDateTime referredAt;

    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;

    @Column(name = "in_transit_at")
    private LocalDateTime inTransitAt;

    @Column(name = "arrived_at")
    private LocalDateTime arrivedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "rejection_reason", length = 1000)
    private String rejectionReason;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    @Column(name = "cancellation_reason", length = 1000)
    private String cancellationReason;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    // =========================================================
    // JPA PRE-PERSIST
    // =========================================================

    @PrePersist
    public void prePersist() {

        if (referredAt == null) {
            referredAt = LocalDateTime.now();
        }

        if (status == null) {
            status = ReferralStatus.PENDING;
        }
    }

    public Referral() {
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

    public String getReferralNumber() {
        return referralNumber;
    }

    public void setReferralNumber(
            String referralNumber) {

        this.referralNumber = referralNumber;
    }

    public PatientVisit getVisit() {
        return visit;
    }

    public void setVisit(
            PatientVisit visit) {

        this.visit = visit;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(
            Patient patient) {

        this.patient = patient;
    }

    public Facility getSourceFacility() {
        return sourceFacility;
    }

    public void setSourceFacility(
            Facility sourceFacility) {

        this.sourceFacility = sourceFacility;
    }

    public Facility getDestinationFacility() {
        return destinationFacility;
    }

    public void setDestinationFacility(
            Facility destinationFacility) {

        this.destinationFacility = destinationFacility;
    }

    public Staff getReferringDoctor() {
        return referringDoctor;
    }

    public void setReferringDoctor(
            Staff referringDoctor) {

        this.referringDoctor = referringDoctor;
    }

    public Staff getReceivingDoctor() {
        return receivingDoctor;
    }

    public void setReceivingDoctor(
            Staff receivingDoctor) {

        this.receivingDoctor = receivingDoctor;
    }

    public String getReferralReason() {
        return referralReason;
    }

    public void setReferralReason(
            String referralReason) {

        this.referralReason = referralReason;
    }

    public String getClinicalSummary() {
        return clinicalSummary;
    }

    public void setClinicalSummary(
            String clinicalSummary) {

        this.clinicalSummary = clinicalSummary;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(
            RiskLevel riskLevel) {

        this.riskLevel = riskLevel;
    }

    public ReferralStatus getStatus() {
        return status;
    }

    public void setStatus(
            ReferralStatus status) {

        this.status = status;
    }

    public LocalDateTime getReferredAt() {
        return referredAt;
    }

    public void setReferredAt(
            LocalDateTime referredAt) {

        this.referredAt = referredAt;
    }

    public LocalDateTime getAcceptedAt() {
        return acceptedAt;
    }

    public void setAcceptedAt(
            LocalDateTime acceptedAt) {

        this.acceptedAt = acceptedAt;
    }

    public LocalDateTime getInTransitAt() {
        return inTransitAt;
    }

    public void setInTransitAt(
            LocalDateTime inTransitAt) {

        this.inTransitAt = inTransitAt;
    }

    public LocalDateTime getArrivedAt() {
        return arrivedAt;
    }

    public void setArrivedAt(
            LocalDateTime arrivedAt) {

        this.arrivedAt = arrivedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(
            LocalDateTime completedAt) {

        this.completedAt = completedAt;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(
            String rejectionReason) {

        this.rejectionReason = rejectionReason;
    }

    public LocalDateTime getRejectedAt() {
        return rejectedAt;
    }

    public void setRejectedAt(
            LocalDateTime rejectedAt) {

        this.rejectedAt = rejectedAt;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }
}