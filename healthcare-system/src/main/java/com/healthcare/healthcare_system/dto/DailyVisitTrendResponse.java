package com.healthcare.healthcare_system.dto;

import java.time.LocalDate;

public class DailyVisitTrendResponse {

    private LocalDate date;
    private Long visitCount;

    public DailyVisitTrendResponse() {
    }

    public DailyVisitTrendResponse(
            LocalDate date,
            Long visitCount) {

        this.date = date;
        this.visitCount = visitCount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Long getVisitCount() {
        return visitCount;
    }

    public void setVisitCount(Long visitCount) {
        this.visitCount = visitCount;
    }
}