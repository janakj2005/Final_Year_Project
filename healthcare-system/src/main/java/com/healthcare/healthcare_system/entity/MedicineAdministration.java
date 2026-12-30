package com.healthcare.healthcare_system.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "medicine_administrations")
public class MedicineAdministration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================================================
    // PATIENT VISIT
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "visit_id", nullable = false)
    private PatientVisit visit;

    // =========================================================
    // INVENTORY BATCH USED
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_id", nullable = false)
    private MedicineInventory inventory;

    // =========================================================
    // QUANTITY ADMINISTERED
    // =========================================================

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    // =========================================================
    // DOSAGE / INSTRUCTIONS
    // =========================================================

    @Column(name = "dosage", length = 200)
    private String dosage;

    @Column(name = "instructions", length = 1000)
    private String instructions;

    // =========================================================
    // ADMINISTRATION TIME
    // =========================================================

    @Column(name = "administered_at", nullable = false)
    private LocalDateTime administeredAt;

    @PrePersist
    public void prePersist() {

        if (administeredAt == null) {
            administeredAt = LocalDateTime.now();
        }
    }

    // =========================================================
    // PRESCRIPTION ITEM
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prescription_item_id")
    private PrescriptionItem prescriptionItem;

    public PrescriptionItem getPrescriptionItem() {
        return prescriptionItem;
    }

    public void setPrescriptionItem(
            PrescriptionItem prescriptionItem) {

        this.prescriptionItem = prescriptionItem;
    }

    public MedicineAdministration() {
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

    public void setVisit(
            PatientVisit visit) {

        this.visit = visit;
    }

    public MedicineInventory getInventory() {
        return inventory;
    }

    public void setInventory(
            MedicineInventory inventory) {

        this.inventory = inventory;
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