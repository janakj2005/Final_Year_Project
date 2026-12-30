package com.healthcare.healthcare_system.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(
    name = "patient_visits",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_visit_number",
            columnNames = "visit_number"
        )
    }
)
public class PatientVisit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================================================
    // VISIT NUMBER
    // =========================================================

    @Column(name = "visit_number", nullable = false, unique = true)
    private String visitNumber;

    // =========================================================
    // PATIENT
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    // =========================================================
    // FACILITY
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "facility_id", nullable = false)
    private Facility facility;

    // =========================================================
    // GENERAL SYMPTOM DESCRIPTION
    // =========================================================

    @Column(length = 1500)
    private String symptoms;

    // =========================================================
    // VITAL SIGNS
    // =========================================================

    private Double temperature;

    private Integer systolicBp;

    private Integer diastolicBp;

    private Integer heartRate;

    private Integer respiratoryRate;

    private Double oxygenSaturation;

    private Double weight;

    private Double height;

    // =========================================================
    // STRUCTURED SYMPTOMS USED BY ML
    // =========================================================

    @Column(nullable = false)
    private int fever = 0;

    @Column(nullable = false)
    private int cough = 0;

    @Column(nullable = false)
    private int headache = 0;

    @Column(nullable = false)
    private int fatigue = 0;

    @Column(nullable = false)
    private int breathlessness = 0;

    @Column(name = "chest_pain", nullable = false)
    private int chestPain = 0;

    @Column(nullable = false)
    private int vomiting = 0;

    @Column(nullable = false)
    private int diarrhea = 0;

    @Column(nullable = false)
    private int dizziness = 0;

    @Column(name = "sore_throat", nullable = false)
    private int soreThroat = 0;

    @Column(name = "body_pain", nullable = false)
    private int bodyPain = 0;

    // =========================================================
    // ML RISK PREDICTION
    // =========================================================

    @Column(name = "predicted_risk_level")
    private String predictedRiskLevel;

    @Column(name = "risk_confidence")
    private Double riskConfidence;

    // =========================================================
    // ML DISEASE / CONDITION PREDICTIONS
    // =========================================================

    @Column(name = "prediction_1")
    private String prediction1;

    @Column(name = "prediction_1_probability")
    private Double prediction1Probability;

    @Column(name = "prediction_2")
    private String prediction2;

    @Column(name = "prediction_2_probability")
    private Double prediction2Probability;

    @Column(name = "prediction_3")
    private String prediction3;

    @Column(name = "prediction_3_probability")
    private Double prediction3Probability;

    // =========================================================
    // ML METADATA
    // =========================================================

    @Column(name = "ml_prediction_time")
    private LocalDateTime mlPredictionTime;

    // =========================================================
    // DOCTOR CONSULTATION TIMING
    // =========================================================

    @Column(name = "waiting_for_doctor_at")
    private LocalDateTime waitingForDoctorAt;

    @Column(name = "consultation_started_at")
    private LocalDateTime consultationStartedAt;

    @Column(name = "diagnosed_at")
    private LocalDateTime diagnosedAt;

    @Column(name = "treatment_completed_at")
    private LocalDateTime treatmentCompletedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    // =========================================================
    // ASSIGNED / CONSULTING DOCTOR
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id")
    private Staff doctor;

    // =========================================================
    // DOCTOR DIAGNOSIS
    // =========================================================

    @Column(name = "final_diagnosis", length = 1000)
    private String finalDiagnosis;

    @Column(name = "doctor_notes", length = 2000)
    private String doctorNotes;

    @Column(name = "treatment_plan", length = 2000)
    private String treatmentPlan;

    @Column(name = "prescription", length = 2000)
    private String prescription;

    // =========================================================
    // NOTES
    // =========================================================

    @Column(length = 1500)
    private String notes;

    // =========================================================
    // VISIT INFORMATION
    // =========================================================

    @Column(nullable = false)
    private LocalDateTime visitTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VisitStatus status;

    // =========================================================
    // SOURCE REFERRAL
    // Only used when this visit was created from a referral
    // =========================================================

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "source_referral_id",
        unique = true
    )
    private Referral sourceReferral;

    // =========================================================
    // PRE PERSIST
    // =========================================================

    @PrePersist
    public void prePersist() {

        if (visitTime == null) {
            visitTime = LocalDateTime.now();
        }

        if (status == null) {
            status = VisitStatus.REGISTERED;
        }
    }

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public PatientVisit() {
    }

    // =========================================================
    // GETTERS AND SETTERS
    // =========================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getVisitNumber() {
        return visitNumber;
    }

    public void setVisitNumber(String visitNumber) {
        this.visitNumber = visitNumber;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Facility getFacility() {
        return facility;
    }

    public void setFacility(Facility facility) {
        this.facility = facility;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Integer getSystolicBp() {
        return systolicBp;
    }

    public void setSystolicBp(Integer systolicBp) {
        this.systolicBp = systolicBp;
    }

    public Integer getDiastolicBp() {
        return diastolicBp;
    }

    public void setDiastolicBp(Integer diastolicBp) {
        this.diastolicBp = diastolicBp;
    }

    public Integer getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(Integer heartRate) {
        this.heartRate = heartRate;
    }

    public Integer getRespiratoryRate() {
        return respiratoryRate;
    }

    public void setRespiratoryRate(Integer respiratoryRate) {
        this.respiratoryRate = respiratoryRate;
    }

    public Double getOxygenSaturation() {
        return oxygenSaturation;
    }

    public void setOxygenSaturation(Double oxygenSaturation) {
        this.oxygenSaturation = oxygenSaturation;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public Double getHeight() {
        return height;
    }

    public void setHeight(Double height) {
        this.height = height;
    }

    // =========================================================
    // STRUCTURED SYMPTOM GETTERS / SETTERS
    // =========================================================

    public int getFever() {
        return fever;
    }

    public void setFever(int fever) {
        this.fever = fever;
    }

    public int getCough() {
        return cough;
    }

    public void setCough(int cough) {
        this.cough = cough;
    }

    public int getHeadache() {
        return headache;
    }

    public void setHeadache(int headache) {
        this.headache = headache;
    }

    public int getFatigue() {
        return fatigue;
    }

    public void setFatigue(int fatigue) {
        this.fatigue = fatigue;
    }

    public int getBreathlessness() {
        return breathlessness;
    }

    public void setBreathlessness(int breathlessness) {
        this.breathlessness = breathlessness;
    }

    public int getChestPain() {
        return chestPain;
    }

    public void setChestPain(int chestPain) {
        this.chestPain = chestPain;
    }

    public int getVomiting() {
        return vomiting;
    }

    public void setVomiting(int vomiting) {
        this.vomiting = vomiting;
    }

    public int getDiarrhea() {
        return diarrhea;
    }

    public void setDiarrhea(int diarrhea) {
        this.diarrhea = diarrhea;
    }

    public int getDizziness() {
        return dizziness;
    }

    public void setDizziness(int dizziness) {
        this.dizziness = dizziness;
    }

    public int getSoreThroat() {
        return soreThroat;
    }

    public void setSoreThroat(int soreThroat) {
        this.soreThroat = soreThroat;
    }

    public int getBodyPain() {
        return bodyPain;
    }

    public void setBodyPain(int bodyPain) {
        this.bodyPain = bodyPain;
    }

    // =========================================================
    // ML RESULT GETTERS / SETTERS
    // =========================================================

    public String getPredictedRiskLevel() {
        return predictedRiskLevel;
    }

    public void setPredictedRiskLevel(
            String predictedRiskLevel) {

        this.predictedRiskLevel = predictedRiskLevel;
    }

    public Double getRiskConfidence() {
        return riskConfidence;
    }

    public void setRiskConfidence(
            Double riskConfidence) {

        this.riskConfidence = riskConfidence;
    }

    public String getPrediction1() {
        return prediction1;
    }

    public void setPrediction1(
            String prediction1) {

        this.prediction1 = prediction1;
    }

    public Double getPrediction1Probability() {
        return prediction1Probability;
    }

    public void setPrediction1Probability(
            Double prediction1Probability) {

        this.prediction1Probability =
                prediction1Probability;
    }

    public String getPrediction2() {
        return prediction2;
    }

    public void setPrediction2(
            String prediction2) {

        this.prediction2 = prediction2;
    }

    public Double getPrediction2Probability() {
        return prediction2Probability;
    }

    public void setPrediction2Probability(
            Double prediction2Probability) {

        this.prediction2Probability =
                prediction2Probability;
    }

    public String getPrediction3() {
        return prediction3;
    }

    public void setPrediction3(
            String prediction3) {

        this.prediction3 = prediction3;
    }

    public Double getPrediction3Probability() {
        return prediction3Probability;
    }

    public void setPrediction3Probability(
            Double prediction3Probability) {

        this.prediction3Probability =
                prediction3Probability;
    }

    public LocalDateTime getMlPredictionTime() {
        return mlPredictionTime;
    }

    public void setMlPredictionTime(
            LocalDateTime mlPredictionTime) {

        this.mlPredictionTime = mlPredictionTime;
    }

    // =========================================================
    // NOTES
    // =========================================================

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    // =========================================================
    // VISIT
    // =========================================================

    public LocalDateTime getVisitTime() {
        return visitTime;
    }

    public void setVisitTime(
            LocalDateTime visitTime) {

        this.visitTime = visitTime;
    }

    public VisitStatus getStatus() {
        return status;
    }

    public void setStatus(
            VisitStatus status) {

        this.status = status;
    }

    // =========================================================
    // DOCTOR TIMING
    // =========================================================

    public LocalDateTime getWaitingForDoctorAt() {
        return waitingForDoctorAt;
    }

    public void setWaitingForDoctorAt(
            LocalDateTime waitingForDoctorAt) {

        this.waitingForDoctorAt = waitingForDoctorAt;
    }

    public LocalDateTime getConsultationStartedAt() {
        return consultationStartedAt;
    }

    public void setConsultationStartedAt(
            LocalDateTime consultationStartedAt) {

        this.consultationStartedAt =
                consultationStartedAt;
    }

    public LocalDateTime getDiagnosedAt() {
        return diagnosedAt;
    }

    public void setDiagnosedAt(
            LocalDateTime diagnosedAt) {

        this.diagnosedAt = diagnosedAt;
    }

    public LocalDateTime getTreatmentCompletedAt() {
        return treatmentCompletedAt;
    }

    public void setTreatmentCompletedAt(
            LocalDateTime treatmentCompletedAt) {

        this.treatmentCompletedAt =
                treatmentCompletedAt;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(
            LocalDateTime closedAt) {

        this.closedAt = closedAt;
    }

    // =========================================================
    // DOCTOR
    // =========================================================

    public Staff getDoctor() {
        return doctor;
    }

    public void setDoctor(Staff doctor) {
        this.doctor = doctor;
    }

    // =========================================================
    // DIAGNOSIS
    // =========================================================

    public String getFinalDiagnosis() {
        return finalDiagnosis;
    }

    public void setFinalDiagnosis(
            String finalDiagnosis) {

        this.finalDiagnosis = finalDiagnosis;
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }

    public void setDoctorNotes(
            String doctorNotes) {

        this.doctorNotes = doctorNotes;
    }

    public String getTreatmentPlan() {
        return treatmentPlan;
    }

    public void setTreatmentPlan(
            String treatmentPlan) {

        this.treatmentPlan = treatmentPlan;
    }

    public String getPrescription() {
        return prescription;
    }

    public void setPrescription(
            String prescription) {

        this.prescription = prescription;
    }

    // =========================================================
    // SOURCE REFERRAL
    // =========================================================

    public Referral getSourceReferral() {
        return sourceReferral;
    }

    public void setSourceReferral(
            Referral sourceReferral) {

        this.sourceReferral = sourceReferral;
    }
}