package com.healthcare.healthcare_system.dto;

public class DistrictMonitoringResponse {

    private String district;

    private long totalFacilities;
    private long totalDoctors;
    private long totalPatients;
    private long totalVisits;

    private long waitingPatients;
    private long patientsInConsultation;
    private long completedTreatments;

    private long criticalRiskPatients;
    private long highRiskPatients;
    private long activeCriticalPatients;

    private long pendingReferrals;
    private long activeReferrals;

    private long facilitiesRequiringAttention;

    private String attentionLevel;
    private String attentionReason;

    public String getAttentionLevel() {
        return attentionLevel;
    }

    public void setAttentionLevel(String attentionLevel) {
        this.attentionLevel = attentionLevel;
    }

    public String getAttentionReason() {
        return attentionReason;
    }

    public void setAttentionReason(String attentionReason) {
        this.attentionReason = attentionReason;
    }

    public DistrictMonitoringResponse() {
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public long getTotalFacilities() {
        return totalFacilities;
    }

    public void setTotalFacilities(long totalFacilities) {
        this.totalFacilities = totalFacilities;
    }

    public long getTotalDoctors() {
        return totalDoctors;
    }

    public void setTotalDoctors(long totalDoctors) {
        this.totalDoctors = totalDoctors;
    }

    public long getTotalPatients() {
        return totalPatients;
    }

    public void setTotalPatients(long totalPatients) {
        this.totalPatients = totalPatients;
    }

    public long getTotalVisits() {
        return totalVisits;
    }

    public void setTotalVisits(long totalVisits) {
        this.totalVisits = totalVisits;
    }

    public long getWaitingPatients() {
        return waitingPatients;
    }

    public void setWaitingPatients(long waitingPatients) {
        this.waitingPatients = waitingPatients;
    }

    public long getPatientsInConsultation() {
        return patientsInConsultation;
    }

    public void setPatientsInConsultation(
            long patientsInConsultation) {

        this.patientsInConsultation = patientsInConsultation;
    }

    public long getCompletedTreatments() {
        return completedTreatments;
    }

    public void setCompletedTreatments(
            long completedTreatments) {

        this.completedTreatments = completedTreatments;
    }

    public long getCriticalRiskPatients() {
        return criticalRiskPatients;
    }

    public void setCriticalRiskPatients(
            long criticalRiskPatients) {

        this.criticalRiskPatients = criticalRiskPatients;
    }

    public long getHighRiskPatients() {
        return highRiskPatients;
    }

    public void setHighRiskPatients(
            long highRiskPatients) {

        this.highRiskPatients = highRiskPatients;
    }

    public long getActiveCriticalPatients() {
        return activeCriticalPatients;
    }

    public void setActiveCriticalPatients(
            long activeCriticalPatients) {

        this.activeCriticalPatients = activeCriticalPatients;
    }

    public long getPendingReferrals() {
        return pendingReferrals;
    }

    public void setPendingReferrals(
            long pendingReferrals) {

        this.pendingReferrals = pendingReferrals;
    }

    public long getActiveReferrals() {
        return activeReferrals;
    }

    public void setActiveReferrals(
            long activeReferrals) {

        this.activeReferrals = activeReferrals;
    }

    public long getFacilitiesRequiringAttention() {
        return facilitiesRequiringAttention;
    }

    public void setFacilitiesRequiringAttention(
            long facilitiesRequiringAttention) {

        this.facilitiesRequiringAttention = facilitiesRequiringAttention;
    }
}