package com.healthcare.healthcare_system.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "prescription_items")
public class PrescriptionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================================================
    // PATIENT VISIT
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "visit_id",
            nullable = false
    )
    private PatientVisit visit;

    // =========================================================
    // MEDICINE
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "medicine_id",
            nullable = false
    )
    private Medicine medicine;

    // =========================================================
    // PRESCRIPTION DETAILS
    // =========================================================

    @Column(
            name = "dosage",
            nullable = false,
            length = 200
    )
    private String dosage;

    @Column(
            name = "frequency",
            length = 100
    )
    private String frequency;

    @Column(name = "duration_days")
    private Integer durationDays;

    @Column(
            name = "quantity_prescribed",
            nullable = false
    )
    private Integer quantityPrescribed;

    @Column(
            name = "instructions",
            length = 1000
    )
    private String instructions;

    // =========================================================
    // TIMESTAMP
    // =========================================================

    @Column(
            name = "prescribed_at",
            nullable = false
    )
    private LocalDateTime prescribedAt;

    @PrePersist
    public void prePersist() {

        if (prescribedAt == null) {
            prescribedAt = LocalDateTime.now();
        }
    }

    public PrescriptionItem() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PatientVisit getVisit() {
        return visit;
    }

    public void setVisit(PatientVisit visit) {
        this.visit = visit;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public void setMedicine(Medicine medicine) {
        this.medicine = medicine;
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

    public LocalDateTime getPrescribedAt() {
        return prescribedAt;
    }

    public void setPrescribedAt(
            LocalDateTime prescribedAt) {

        this.prescribedAt = prescribedAt;
    }
}