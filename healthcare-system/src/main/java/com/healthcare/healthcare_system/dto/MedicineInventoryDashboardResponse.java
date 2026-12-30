package com.healthcare.healthcare_system.dto;

public class MedicineInventoryDashboardResponse {

    private Long facilityId;
    private String facilityName;

    private Long totalBatches;
    private Long totalMedicineTypes;

    private Long lowStockBatches;
    private Long expiredBatches;
    private Long expiringSoonBatches;

    private Long totalStockQuantity;

    public MedicineInventoryDashboardResponse() {
    }

    public Long getFacilityId() {
        return facilityId;
    }

    public void setFacilityId(Long facilityId) {
        this.facilityId = facilityId;
    }

    public String getFacilityName() {
        return facilityName;
    }

    public void setFacilityName(String facilityName) {
        this.facilityName = facilityName;
    }

    public Long getTotalBatches() {
        return totalBatches;
    }

    public void setTotalBatches(Long totalBatches) {
        this.totalBatches = totalBatches;
    }

    public Long getTotalMedicineTypes() {
        return totalMedicineTypes;
    }

    public void setTotalMedicineTypes(Long totalMedicineTypes) {
        this.totalMedicineTypes = totalMedicineTypes;
    }

    public Long getLowStockBatches() {
        return lowStockBatches;
    }

    public void setLowStockBatches(Long lowStockBatches) {
        this.lowStockBatches = lowStockBatches;
    }

    public Long getExpiredBatches() {
        return expiredBatches;
    }

    public void setExpiredBatches(Long expiredBatches) {
        this.expiredBatches = expiredBatches;
    }

    public Long getExpiringSoonBatches() {
        return expiringSoonBatches;
    }

    public void setExpiringSoonBatches(
            Long expiringSoonBatches) {

        this.expiringSoonBatches =
                expiringSoonBatches;
    }

    public Long getTotalStockQuantity() {
        return totalStockQuantity;
    }

    public void setTotalStockQuantity(
            Long totalStockQuantity) {

        this.totalStockQuantity =
                totalStockQuantity;
    }
}