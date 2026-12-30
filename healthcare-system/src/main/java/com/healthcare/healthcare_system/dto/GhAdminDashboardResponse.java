package com.healthcare.healthcare_system.dto;

public class GhAdminDashboardResponse {

    private Long facilityId;
    private String facilityName;

    private Long totalDoctors;
    private Long totalPatients;

    private Long waitingPatients;
    private Long patientsInConsultation;
    private Long completedTreatments;

    private Long pendingReferrals;

    private Long totalPerformanceCases;
    private Long totalRewardedCases;
    private Long totalPenaltyCases;
    private Double averageDoctorResponseTime;

    private Long totalNeutralCases;

    private Long activeReferrals;

    private Long completedReferrals;

    private Long rejectedReferrals;
    private Long cancelledReferrals;

    private Long criticalRiskPatients;
    private Long highRiskPatients;
    private Long moderateRiskPatients;
    private Long lowRiskPatients;
    private Long totalVisits;

    private Long todayVisits;

    private Long todayCompletedTreatments;
    private Long todayIncomingReferrals;
    private Long activeCriticalPatients;

    public Long getActiveCriticalPatients() {
        return activeCriticalPatients;
    }

    public void setActiveCriticalPatients(
            Long activeCriticalPatients) {

        this.activeCriticalPatients = activeCriticalPatients;
    }

    public Long getTodayIncomingReferrals() {
        return todayIncomingReferrals;
    }

    public void setTodayIncomingReferrals(
            Long todayIncomingReferrals) {

        this.todayIncomingReferrals = todayIncomingReferrals;
    }

    public Long getTodayCompletedTreatments() {
        return todayCompletedTreatments;
    }

    public void setTodayCompletedTreatments(
            Long todayCompletedTreatments) {

        this.todayCompletedTreatments = todayCompletedTreatments;
    }

    public Long getTodayVisits() {
        return todayVisits;
    }

    public void setTodayVisits(Long todayVisits) {
        this.todayVisits = todayVisits;
    }

    public Long getTotalVisits() {
        return totalVisits;
    }

    public void setTotalVisits(Long totalVisits) {
        this.totalVisits = totalVisits;
    }

    public Long getCriticalRiskPatients() {
        return criticalRiskPatients;
    }

    public void setCriticalRiskPatients(Long criticalRiskPatients) {
        this.criticalRiskPatients = criticalRiskPatients;
    }

    public Long getHighRiskPatients() {
        return highRiskPatients;
    }

    public void setHighRiskPatients(Long highRiskPatients) {
        this.highRiskPatients = highRiskPatients;
    }

    public Long getModerateRiskPatients() {
        return moderateRiskPatients;
    }

    public void setModerateRiskPatients(Long moderateRiskPatients) {
        this.moderateRiskPatients = moderateRiskPatients;
    }

    public Long getLowRiskPatients() {
        return lowRiskPatients;
    }

    public void setLowRiskPatients(Long lowRiskPatients) {
        this.lowRiskPatients = lowRiskPatients;
    }

    public Long getRejectedReferrals() {
        return rejectedReferrals;
    }

    public void setRejectedReferrals(Long rejectedReferrals) {
        this.rejectedReferrals = rejectedReferrals;
    }

    public Long getCancelledReferrals() {
        return cancelledReferrals;
    }

    public void setCancelledReferrals(Long cancelledReferrals) {
        this.cancelledReferrals = cancelledReferrals;
    }

    public Long getCompletedReferrals() {
        return completedReferrals;
    }

    public void setCompletedReferrals(Long completedReferrals) {
        this.completedReferrals = completedReferrals;
    }

    public Long getActiveReferrals() {
        return activeReferrals;
    }

    public void setActiveReferrals(Long activeReferrals) {
        this.activeReferrals = activeReferrals;
    }

    public Long getTotalNeutralCases() {
        return totalNeutralCases;
    }

    public void setTotalNeutralCases(
            Long totalNeutralCases) {

        this.totalNeutralCases = totalNeutralCases;
    }

    public Long getTotalPerformanceCases() {
        return totalPerformanceCases;
    }

    public void setTotalPerformanceCases(
            Long totalPerformanceCases) {
        this.totalPerformanceCases = totalPerformanceCases;
    }

    public Long getTotalRewardedCases() {
        return totalRewardedCases;
    }

    public void setTotalRewardedCases(
            Long totalRewardedCases) {
        this.totalRewardedCases = totalRewardedCases;
    }

    public Long getTotalPenaltyCases() {
        return totalPenaltyCases;
    }

    public void setTotalPenaltyCases(
            Long totalPenaltyCases) {
        this.totalPenaltyCases = totalPenaltyCases;
    }

    public Double getAverageDoctorResponseTime() {
        return averageDoctorResponseTime;
    }

    public void setAverageDoctorResponseTime(
            Double averageDoctorResponseTime) {
        this.averageDoctorResponseTime = averageDoctorResponseTime;
    }

    public GhAdminDashboardResponse() {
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

    public Long getTotalDoctors() {
        return totalDoctors;
    }

    public void setTotalDoctors(Long totalDoctors) {
        this.totalDoctors = totalDoctors;
    }

    public Long getTotalPatients() {
        return totalPatients;
    }

    public void setTotalPatients(Long totalPatients) {
        this.totalPatients = totalPatients;
    }

    public Long getWaitingPatients() {
        return waitingPatients;
    }

    public void setWaitingPatients(Long waitingPatients) {
        this.waitingPatients = waitingPatients;
    }

    public Long getPatientsInConsultation() {
        return patientsInConsultation;
    }

    public void setPatientsInConsultation(
            Long patientsInConsultation) {

        this.patientsInConsultation = patientsInConsultation;
    }

    public Long getCompletedTreatments() {
        return completedTreatments;
    }

    public void setCompletedTreatments(
            Long completedTreatments) {

        this.completedTreatments = completedTreatments;
    }

    public Long getPendingReferrals() {
        return pendingReferrals;
    }

    public void setPendingReferrals(
            Long pendingReferrals) {

        this.pendingReferrals = pendingReferrals;
    }
}