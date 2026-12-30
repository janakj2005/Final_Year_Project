package com.healthcare.healthcare_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DiagnosisRequest {

    @NotBlank(message = "Final diagnosis is required")
    @Size(max = 1000)
    private String finalDiagnosis;

    @Size(max = 2000)
    private String doctorNotes;

    @Size(max = 2000)
    private String treatmentPlan;

    @Size(max = 2000)
    private String prescription;

    public DiagnosisRequest() {
    }

    public String getFinalDiagnosis() {
        return finalDiagnosis;
    }

    public void setFinalDiagnosis(String finalDiagnosis) {
        this.finalDiagnosis = finalDiagnosis;
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }

    public void setDoctorNotes(String doctorNotes) {
        this.doctorNotes = doctorNotes;
    }

    public String getTreatmentPlan() {
        return treatmentPlan;
    }

    public void setTreatmentPlan(String treatmentPlan) {
        this.treatmentPlan = treatmentPlan;
    }

    public String getPrescription() {
        return prescription;
    }

    public void setPrescription(String prescription) {
        this.prescription = prescription;
    }
}