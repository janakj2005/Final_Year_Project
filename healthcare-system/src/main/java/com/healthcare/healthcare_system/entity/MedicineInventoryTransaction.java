package com.healthcare.healthcare_system.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "medicine_inventory_transactions")
public class MedicineInventoryTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================================================
    // INVENTORY BATCH
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "inventory_id",
            nullable = false
    )
    private MedicineInventory inventory;

    // =========================================================
    // TRANSACTION TYPE
    // =========================================================

    @Enumerated(EnumType.STRING)
    @Column(
            name = "transaction_type",
            nullable = false
    )
    private InventoryTransactionType transactionType;

    // =========================================================
    // QUANTITY
    // =========================================================

    @Column(nullable = false)
    private Integer quantity;

    @Column(
            name = "quantity_before",
            nullable = false
    )
    private Integer quantityBefore;

    @Column(
            name = "quantity_after",
            nullable = false
    )
    private Integer quantityAfter;

    // =========================================================
    // OPTIONAL NOTE
    // =========================================================

    @Column(
            name = "remarks",
            length = 1000
    )
    private String remarks;

    // =========================================================
    // TIMESTAMP
    // =========================================================

    @Column(
            name = "created_at",
            nullable = false
    )
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public MedicineInventoryTransaction() {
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

    public MedicineInventory getInventory() {
        return inventory;
    }

    public void setInventory(
            MedicineInventory inventory) {

        this.inventory = inventory;
    }

    public InventoryTransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(
            InventoryTransactionType transactionType) {

        this.transactionType = transactionType;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getQuantityBefore() {
        return quantityBefore;
    }

    public void setQuantityBefore(
            Integer quantityBefore) {

        this.quantityBefore = quantityBefore;
    }

    public Integer getQuantityAfter() {
        return quantityAfter;
    }

    public void setQuantityAfter(
            Integer quantityAfter) {

        this.quantityAfter = quantityAfter;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(
            LocalDateTime createdAt) {

        this.createdAt = createdAt;
    }
}