package com.healthcare.healthcare_system.dto;

public class DoctorPerformanceSummaryResponse {

    private Long doctorId;
    private String doctorName;

    private Integer totalPoints;
    private Integer totalCases;

    private Double averageResponseTimeMinutes;
    private String performanceRating;

    private Integer rewardedCases;
    private Integer penaltyCases;
    private Integer neutralCases;

    public Integer getRewardedCases() {
        return rewardedCases;
    }

    public void setRewardedCases(Integer rewardedCases) {
        this.rewardedCases = rewardedCases;
    }

    public Integer getPenaltyCases() {
        return penaltyCases;
    }

    public void setPenaltyCases(Integer penaltyCases) {
        this.penaltyCases = penaltyCases;
    }

    public Integer getNeutralCases() {
        return neutralCases;
    }

    public void setNeutralCases(Integer neutralCases) {
        this.neutralCases = neutralCases;
    }

    public String getPerformanceRating() {
        return performanceRating;
    }

    public void setPerformanceRating(
            String performanceRating) {

        this.performanceRating = performanceRating;
    }

    public Double getAverageResponseTimeMinutes() {
        return averageResponseTimeMinutes;
    }

    public void setAverageResponseTimeMinutes(
            Double averageResponseTimeMinutes) {

        this.averageResponseTimeMinutes = averageResponseTimeMinutes;
    }

    public DoctorPerformanceSummaryResponse() {
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public Integer getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
    }

    public Integer getTotalCases() {
        return totalCases;
    }

    public void setTotalCases(Integer totalCases) {
        this.totalCases = totalCases;
    }
}