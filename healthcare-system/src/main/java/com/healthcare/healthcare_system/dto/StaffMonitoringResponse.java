package com.healthcare.healthcare_system.dto;

public class StaffMonitoringResponse {

    private Long facilityId;
    private String facilityName;

    private long totalStaff;
    private long activeStaff;
    private long inactiveStaff;
    private long onLeaveStaff;
    private long suspendedStaff;

    private long onDutyStaff;

    public StaffMonitoringResponse() {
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

    public long getTotalStaff() {
        return totalStaff;
    }

    public void setTotalStaff(long totalStaff) {
        this.totalStaff = totalStaff;
    }

    public long getActiveStaff() {
        return activeStaff;
    }

    public void setActiveStaff(long activeStaff) {
        this.activeStaff = activeStaff;
    }

    public long getInactiveStaff() {
        return inactiveStaff;
    }

    public void setInactiveStaff(long inactiveStaff) {
        this.inactiveStaff = inactiveStaff;
    }

    public long getOnLeaveStaff() {
        return onLeaveStaff;
    }

    public void setOnLeaveStaff(long onLeaveStaff) {
        this.onLeaveStaff = onLeaveStaff;
    }

    public long getSuspendedStaff() {
        return suspendedStaff;
    }

    public void setSuspendedStaff(long suspendedStaff) {
        this.suspendedStaff = suspendedStaff;
    }

    public long getOnDutyStaff() {
        return onDutyStaff;
    }

    public void setOnDutyStaff(long onDutyStaff) {
        this.onDutyStaff = onDutyStaff;
    }
}