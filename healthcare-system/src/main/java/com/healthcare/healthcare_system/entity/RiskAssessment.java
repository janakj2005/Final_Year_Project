package com.healthcare.healthcare_system.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "risk_assessments")
public class RiskAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "visit_id",
        nullable = false,
        unique = true
    )
    private PatientVisit visit;

    @Column(nullable = false)
    private Double riskScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RiskLevel riskLevel;

    private Double confidence;

    @Column(length = 500)
    private String predictedDisease1;

    private Double disease1Confidence;

    @Column(length = 500)
    private String predictedDisease2;

    private Double disease2Confidence;

    @Column(length = 500)
    private String predictedDisease3;

    private Double disease3Confidence;

    @Column(length = 1500)
    private String recommendation;

    @Column(length = 2000)
    private String explanation;

    private String modelVersion;

    @Column(nullable = false)
    private LocalDateTime predictedAt;

    @PrePersist
    public void prePersist() {

        if (predictedAt == null) {
            predictedAt = LocalDateTime.now();
        }
    }

    public RiskAssessment() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PatientVisit getVisit() {
        return visit;
    }

    public void setVisit(PatientVisit visit) {
        this.visit = visit;
    }

    public Double getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(Double riskScore) {
        this.riskScore = riskScore;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    public String getPredictedDisease1() {
        return predictedDisease1;
    }

    public void setPredictedDisease1(String predictedDisease1) {
        this.predictedDisease1 = predictedDisease1;
    }

    public Double getDisease1Confidence() {
        return disease1Confidence;
    }

    public void setDisease1Confidence(Double disease1Confidence) {
        this.disease1Confidence = disease1Confidence;
    }

    public String getPredictedDisease2() {
        return predictedDisease2;
    }

    public void setPredictedDisease2(String predictedDisease2) {
        this.predictedDisease2 = predictedDisease2;
    }

    public Double getDisease2Confidence() {
        return disease2Confidence;
    }

    public void setDisease2Confidence(Double disease2Confidence) {
        this.disease2Confidence = disease2Confidence;
    }

    public String getPredictedDisease3() {
        return predictedDisease3;
    }

    public void setPredictedDisease3(String predictedDisease3) {
        this.predictedDisease3 = predictedDisease3;
    }

    public Double getDisease3Confidence() {
        return disease3Confidence;
    }

    public void setDisease3Confidence(Double disease3Confidence) {
        this.disease3Confidence = disease3Confidence;
    }

    public String getRecommendation() {
        return recommendation;
    }

    public void setRecommendation(String recommendation) {
        this.recommendation = recommendation;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public void setModelVersion(String modelVersion) {
        this.modelVersion = modelVersion;
    }

    public LocalDateTime getPredictedAt() {
        return predictedAt;
    }

    public void setPredictedAt(LocalDateTime predictedAt) {
        this.predictedAt = predictedAt;
    }
}