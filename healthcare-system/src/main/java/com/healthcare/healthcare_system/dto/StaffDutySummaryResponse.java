package com.healthcare.healthcare_system.dto;

import java.time.LocalDate;

public class StaffDutySummaryResponse {

    private Long facilityId;
    private String facilityName;
    private LocalDate dutyDate;

    private long totalScheduled;
    private long onDuty;
    private long completed;
    private long absent;
    private long cancelled;

    private long totalDuties;

    public long getTotalDuties() {
        return totalDuties;
    }

    public void setTotalDuties(long totalDuties) {
        this.totalDuties = totalDuties;
    }

    public StaffDutySummaryResponse() {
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

    public LocalDate getDutyDate() {
        return dutyDate;
    }

    public void setDutyDate(LocalDate dutyDate) {
        this.dutyDate = dutyDate;
    }

    public long getTotalScheduled() {
        return totalScheduled;
    }

    public void setTotalScheduled(long totalScheduled) {
        this.totalScheduled = totalScheduled;
    }

    public long getOnDuty() {
        return onDuty;
    }

    public void setOnDuty(long onDuty) {
        this.onDuty = onDuty;
    }

    public long getCompleted() {
        return completed;
    }

    public void setCompleted(long completed) {
        this.completed = completed;
    }

    public long getAbsent() {
        return absent;
    }

    public void setAbsent(long absent) {
        this.absent = absent;
    }

    public long getCancelled() {
        return cancelled;
    }

    public void setCancelled(long cancelled) {
        this.cancelled = cancelled;
    }
}