package com.healthcare.healthcare_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class MedicineRequest {

    @NotBlank(message = "Medicine code is required")
    @Size(max = 50)
    private String medicineCode;

    @NotBlank(message = "Medicine name is required")
    @Size(max = 150)
    private String medicineName;

    @Size(max = 150)
    private String genericName;

    @Size(max = 150)
    private String manufacturer;

    @Size(max = 100)
    private String category;

    @Size(max = 100)
    private String dosageForm;

    @Size(max = 100)
    private String strength;

    public MedicineRequest() {
    }

    public String getMedicineCode() {
        return medicineCode;
    }

    public void setMedicineCode(String medicineCode) {
        this.medicineCode = medicineCode;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public String getGenericName() {
        return genericName;
    }

    public void setGenericName(String genericName) {
        this.genericName = genericName;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDosageForm() {
        return dosageForm;
    }

    public void setDosageForm(String dosageForm) {
        this.dosageForm = dosageForm;
    }

    public String getStrength() {
        return strength;
    }

    public void setStrength(String strength) {
        this.strength = strength;
    }
}