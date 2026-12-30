package com.healthcare.healthcare_system.dto;

public class StateHeadDashboardResponse {

    // =========================================================
    // STATE INFORMATION
    // =========================================================

    private String state;

    private int totalFacilities;

    // =========================================================
    // DOCTORS AND PATIENTS
    // =========================================================

    private long totalDoctors;

    private long totalPatients;

    private long totalVisits;

    private long todayVisits;

    // =========================================================
    // PATIENT FLOW
    // =========================================================

    private long waitingPatients;

    private long patientsInConsultation;

    private long completedTreatments;

    private long todayCompletedTreatments;

    // =========================================================
    // REFERRALS
    // =========================================================

    private long pendingReferrals;

    private long activeReferrals;

    private long completedReferrals;

    private long rejectedReferrals;

    private long cancelledReferrals;

    private long todayIncomingReferrals;

    // =========================================================
    // ML RISK DISTRIBUTION
    // =========================================================

    private long criticalRiskPatients;

    private long highRiskPatients;

    private long moderateRiskPatients;

    private long lowRiskPatients;

    private long activeCriticalPatients;

    // =========================================================
    // DOCTOR PERFORMANCE
    // =========================================================

    private long totalPerformanceCases;

    private long totalRewardedCases;

    private long totalNeutralCases;

    private long totalPenaltyCases;

    private Double averageDoctorResponseTime;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public StateHeadDashboardResponse() {
    }

    // =========================================================
    // GETTERS AND SETTERS
    // =========================================================

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public int getTotalFacilities() {
        return totalFacilities;
    }

    public void setTotalFacilities(int totalFacilities) {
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

    public long getTodayVisits() {
        return todayVisits;
    }

    public void setTodayVisits(long todayVisits) {
        this.todayVisits = todayVisits;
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

        this.patientsInConsultation =
                patientsInConsultation;
    }

    public long getCompletedTreatments() {
        return completedTreatments;
    }

    public void setCompletedTreatments(
            long completedTreatments) {

        this.completedTreatments =
                completedTreatments;
    }

    public long getTodayCompletedTreatments() {
        return todayCompletedTreatments;
    }

    public void setTodayCompletedTreatments(
            long todayCompletedTreatments) {

        this.todayCompletedTreatments =
                todayCompletedTreatments;
    }

    public long getPendingReferrals() {
        return pendingReferrals;
    }

    public void setPendingReferrals(
            long pendingReferrals) {

        this.pendingReferrals =
                pendingReferrals;
    }

    public long getActiveReferrals() {
        return activeReferrals;
    }

    public void setActiveReferrals(
            long activeReferrals) {

        this.activeReferrals =
                activeReferrals;
    }

    public long getCompletedReferrals() {
        return completedReferrals;
    }

    public void setCompletedReferrals(
            long completedReferrals) {

        this.completedReferrals =
                completedReferrals;
    }

    public long getRejectedReferrals() {
        return rejectedReferrals;
    }

    public void setRejectedReferrals(
            long rejectedReferrals) {

        this.rejectedReferrals =
                rejectedReferrals;
    }

    public long getCancelledReferrals() {
        return cancelledReferrals;
    }

    public void setCancelledReferrals(
            long cancelledReferrals) {

        this.cancelledReferrals =
                cancelledReferrals;
    }

    public long getTodayIncomingReferrals() {
        return todayIncomingReferrals;
    }

    public void setTodayIncomingReferrals(
            long todayIncomingReferrals) {

        this.todayIncomingReferrals =
                todayIncomingReferrals;
    }

    public long getCriticalRiskPatients() {
        return criticalRiskPatients;
    }

    public void setCriticalRiskPatients(
            long criticalRiskPatients) {

        this.criticalRiskPatients =
                criticalRiskPatients;
    }

    public long getHighRiskPatients() {
        return highRiskPatients;
    }

    public void setHighRiskPatients(
            long highRiskPatients) {

        this.highRiskPatients =
                highRiskPatients;
    }

    public long getModerateRiskPatients() {
        return moderateRiskPatients;
    }

    public void setModerateRiskPatients(
            long moderateRiskPatients) {

        this.moderateRiskPatients =
                moderateRiskPatients;
    }

    public long getLowRiskPatients() {
        return lowRiskPatients;
    }

    public void setLowRiskPatients(
            long lowRiskPatients) {

        this.lowRiskPatients =
                lowRiskPatients;
    }

    public long getActiveCriticalPatients() {
        return activeCriticalPatients;
    }

    public void setActiveCriticalPatients(
            long activeCriticalPatients) {

        this.activeCriticalPatients =
                activeCriticalPatients;
    }

    public long getTotalPerformanceCases() {
        return totalPerformanceCases;
    }

    public void setTotalPerformanceCases(
            long totalPerformanceCases) {

        this.totalPerformanceCases =
                totalPerformanceCases;
    }

    public long getTotalRewardedCases() {
        return totalRewardedCases;
    }

    public void setTotalRewardedCases(
            long totalRewardedCases) {

        this.totalRewardedCases =
                totalRewardedCases;
    }

    public long getTotalNeutralCases() {
        return totalNeutralCases;
    }

    public void setTotalNeutralCases(
            long totalNeutralCases) {

        this.totalNeutralCases =
                totalNeutralCases;
    }

    public long getTotalPenaltyCases() {
        return totalPenaltyCases;
    }

    public void setTotalPenaltyCases(
            long totalPenaltyCases) {

        this.totalPenaltyCases =
                totalPenaltyCases;
    }

    public Double getAverageDoctorResponseTime() {
        return averageDoctorResponseTime;
    }

    public void setAverageDoctorResponseTime(
            Double averageDoctorResponseTime) {

        this.averageDoctorResponseTime =
                averageDoctorResponseTime;
    }
}