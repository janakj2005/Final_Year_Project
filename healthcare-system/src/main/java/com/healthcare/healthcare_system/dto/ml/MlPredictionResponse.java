package com.healthcare.healthcare_system.dto.ml;

import java.util.List;
import java.util.Map;

public class MlPredictionResponse {

    private RiskResult risk;

    private List<TopPrediction> topPredictions;

    private ModelInfo modelInfo;

    private String disclaimer;


    public MlPredictionResponse() {
    }


    public RiskResult getRisk() {
        return risk;
    }

    public void setRisk(RiskResult risk) {
        this.risk = risk;
    }


    public List<TopPrediction> getTopPredictions() {
        return topPredictions;
    }

    public void setTopPredictions(
            List<TopPrediction> topPredictions) {

        this.topPredictions = topPredictions;
    }


    public ModelInfo getModelInfo() {
        return modelInfo;
    }

    public void setModelInfo(
            ModelInfo modelInfo) {

        this.modelInfo = modelInfo;
    }


    public String getDisclaimer() {
        return disclaimer;
    }

    public void setDisclaimer(
            String disclaimer) {

        this.disclaimer = disclaimer;
    }


    // ==========================================
    // RISK RESULT
    // ==========================================

    public static class RiskResult {

        private String level;

        private double confidence;

        private Map<String, Double> probabilities;


        public RiskResult() {
        }


        public String getLevel() {
            return level;
        }

        public void setLevel(String level) {
            this.level = level;
        }


        public double getConfidence() {
            return confidence;
        }

        public void setConfidence(
                double confidence) {

            this.confidence = confidence;
        }


        public Map<String, Double> getProbabilities() {
            return probabilities;
        }

        public void setProbabilities(
                Map<String, Double> probabilities) {

            this.probabilities = probabilities;
        }
    }


    // ==========================================
    // TOP PREDICTION
    // ==========================================

    public static class TopPrediction {

        private int rank;

        private String condition;

        private double probability;


        public TopPrediction() {
        }


        public int getRank() {
            return rank;
        }

        public void setRank(int rank) {
            this.rank = rank;
        }


        public String getCondition() {
            return condition;
        }

        public void setCondition(
                String condition) {

            this.condition = condition;
        }


        public double getProbability() {
            return probability;
        }

        public void setProbability(
                double probability) {

            this.probability = probability;
        }
    }


    // ==========================================
    // MODEL INFO
    // ==========================================

    public static class ModelInfo {

        private String riskModel;

        private String diseaseModel;

        private String dataType;


        public ModelInfo() {
        }


        public String getRiskModel() {
            return riskModel;
        }

        public void setRiskModel(
                String riskModel) {

            this.riskModel = riskModel;
        }


        public String getDiseaseModel() {
            return diseaseModel;
        }

        public void setDiseaseModel(
                String diseaseModel) {

            this.diseaseModel = diseaseModel;
        }


        public String getDataType() {
            return dataType;
        }

        public void setDataType(
                String dataType) {

            this.dataType = dataType;
        }
    }
}