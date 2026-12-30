package com.healthcare.healthcare_system.dto;

import java.time.LocalDate;

public class DailyReferralTrendResponse {

    private LocalDate date;
    private Long referralCount;

    public DailyReferralTrendResponse() {
    }

    public DailyReferralTrendResponse(
            LocalDate date,
            Long referralCount) {

        this.date = date;
        this.referralCount = referralCount;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Long getReferralCount() {
        return referralCount;
    }

    public void setReferralCount(
            Long referralCount) {

        this.referralCount = referralCount;
    }
}