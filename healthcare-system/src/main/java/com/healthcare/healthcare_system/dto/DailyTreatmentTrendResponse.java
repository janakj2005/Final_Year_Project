package com.healthcare.healthcare_system.dto;

import java.time.LocalDate;

public class DailyTreatmentTrendResponse {

    private LocalDate date;
    private Long completedTreatmentCount;

    public DailyTreatmentTrendResponse() {
    }

    public DailyTreatmentTrendResponse(
            LocalDate date,
            Long completedTreatmentCount) {

        this.date = date;
        this.completedTreatmentCount =
                completedTreatmentCount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Long getCompletedTreatmentCount() {
        return completedTreatmentCount;
    }

    public void setCompletedTreatmentCount(
            Long completedTreatmentCount) {

        this.completedTreatmentCount =
                completedTreatmentCount;
    }
}