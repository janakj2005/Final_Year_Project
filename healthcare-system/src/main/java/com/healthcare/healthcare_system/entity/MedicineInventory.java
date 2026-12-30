package com.healthcare.healthcare_system.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(
    name = "medicine_inventory",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_facility_medicine_batch",
            columnNames = {
                "facility_id",
                "medicine_id",
                "batch_number"
            }
        )
    }
)
public class MedicineInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================================================
    // FACILITY
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "facility_id",
        nullable = false
    )
    private Facility facility;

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
    // BATCH INFORMATION
    // =========================================================

    @Column(
        name = "batch_number",
        nullable = false
    )
    private String batchNumber;

    @Column(name = "manufacturing_date")
    private LocalDate manufacturingDate;

    @Column(
        name = "expiry_date",
        nullable = false
    )
    private LocalDate expiryDate;

    // =========================================================
    // STOCK
    // =========================================================

    @Column(
        name = "quantity",
        nullable = false
    )
    private Integer quantity;

    @Column(
        name = "minimum_stock_level",
        nullable = false
    )
    private Integer minimumStockLevel;

    // =========================================================
    // TIMESTAMPS
    // =========================================================

    @Column(
        name = "created_at",
        nullable = false
    )
    private LocalDateTime createdAt;

    @Column(
        name = "updated_at",
        nullable = false
    )
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {

        LocalDateTime now =
                LocalDateTime.now();

        if (createdAt == null) {
            createdAt = now;
        }

        updatedAt = now;

        if (quantity == null) {
            quantity = 0;
        }

        if (minimumStockLevel == null) {
            minimumStockLevel = 10;
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public MedicineInventory() {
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

    public Facility getFacility() {
        return facility;
    }

    public void setFacility(
            Facility facility) {

        this.facility = facility;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public void setMedicine(
            Medicine medicine) {

        this.medicine = medicine;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(
            String batchNumber) {

        this.batchNumber = batchNumber;
    }

    public LocalDate getManufacturingDate() {
        return manufacturingDate;
    }

    public void setManufacturingDate(
            LocalDate manufacturingDate) {

        this.manufacturingDate =
                manufacturingDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(
            LocalDate expiryDate) {

        this.expiryDate = expiryDate;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(
            Integer quantity) {

        this.quantity = quantity;
    }

    public Integer getMinimumStockLevel() {
        return minimumStockLevel;
    }

    public void setMinimumStockLevel(
            Integer minimumStockLevel) {

        this.minimumStockLevel =
                minimumStockLevel;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(
            LocalDateTime createdAt) {

        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(
            LocalDateTime updatedAt) {

        this.updatedAt = updatedAt;
    }
}