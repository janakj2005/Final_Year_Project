package com.healthcare.healthcare_system.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.Year;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.healthcare.healthcare_system.dto.DiagnosisRequest;

import com.healthcare.healthcare_system.dto.DoctorAcceptRequest;
import com.healthcare.healthcare_system.entity.Staff;
import com.healthcare.healthcare_system.repository.StaffRepository;

import com.healthcare.healthcare_system.dto.TriageRequest;
import com.healthcare.healthcare_system.dto.TriageResponse;
import com.healthcare.healthcare_system.dto.ml.MlPredictionRequest;
import com.healthcare.healthcare_system.dto.ml.MlPredictionResponse;
import com.healthcare.healthcare_system.entity.Facility;
import com.healthcare.healthcare_system.entity.Patient;
import com.healthcare.healthcare_system.entity.PatientVisit;
import com.healthcare.healthcare_system.entity.VisitStatus;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.FacilityRepository;
import com.healthcare.healthcare_system.repository.PatientRepository;
import com.healthcare.healthcare_system.repository.PatientVisitRepository;

import com.healthcare.healthcare_system.entity.Role;
import com.healthcare.healthcare_system.entity.StaffStatus;
import com.healthcare.healthcare_system.entity.User;
import com.healthcare.healthcare_system.repository.UserRepository;

@Service
public class TriageService {

        private final PatientVisitRepository visitRepository;
        private final PatientRepository patientRepository;
        private final FacilityRepository facilityRepository;
        private final MlPredictionService mlPredictionService;
        private final StaffRepository staffRepository;
        private final DoctorPerformanceService doctorPerformanceService;
        private final NotificationService notificationService;
        private final UserRepository userRepository;
        private final FacilityAccessService facilityAccessService;

        // =========================================================
        // CONSTRUCTOR
        // =========================================================

        public TriageService(
                        PatientVisitRepository visitRepository,
                        PatientRepository patientRepository,
                        FacilityRepository facilityRepository,
                        MlPredictionService mlPredictionService,
                        StaffRepository staffRepository,
                        DoctorPerformanceService doctorPerformanceService,
                        NotificationService notificationService,
                        UserRepository userRepository,
                        FacilityAccessService facilityAccessService) {

                this.visitRepository = visitRepository;
                this.patientRepository = patientRepository;
                this.facilityRepository = facilityRepository;
                this.mlPredictionService = mlPredictionService;
                this.staffRepository = staffRepository;
                this.doctorPerformanceService = doctorPerformanceService;
                this.notificationService = notificationService;
                this.userRepository = userRepository;
                this.facilityAccessService = facilityAccessService;
        }

        // =========================================================
        // CREATE TRIAGE
        // =========================================================

        @Transactional
        public TriageResponse createTriage(
                        TriageRequest request) {

                // -----------------------------------------------------
                // 1. FIND PATIENT
                // -----------------------------------------------------

                Patient patient = patientRepository
                                .findById(request.getPatientId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Patient not found with id: "
                                                                + request.getPatientId()));

                // -----------------------------------------------------
                // 2. FIND FACILITY
                // -----------------------------------------------------

                Facility facility = facilityRepository
                                .findById(request.getFacilityId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Facility not found with id: "
                                                                + request.getFacilityId()));

                // -----------------------------------------------------
                // 3. CREATE VISIT
                // -----------------------------------------------------

                PatientVisit visit = new PatientVisit();

                visit.setPatient(patient);

                visit.setFacility(facility);

                // -----------------------------------------------------
                // 4. SAVE GENERAL TRIAGE INFORMATION
                // -----------------------------------------------------

                visit.setSymptoms(
                                request.getSymptoms());

                visit.setTemperature(
                                request.getTemperature());

                visit.setSystolicBp(
                                request.getSystolicBp());

                visit.setDiastolicBp(
                                request.getDiastolicBp());

                visit.setHeartRate(
                                request.getHeartRate());

                visit.setRespiratoryRate(
                                request.getRespiratoryRate());

                visit.setOxygenSaturation(
                                request.getOxygenSaturation());

                visit.setWeight(
                                request.getWeight());

                visit.setHeight(
                                request.getHeight());

                visit.setNotes(
                                request.getNotes());

                // -----------------------------------------------------
                // 5. SAVE STRUCTURED SYMPTOMS
                // -----------------------------------------------------

                visit.setFever(
                                request.getFever());

                visit.setCough(
                                request.getCough());

                visit.setHeadache(
                                request.getHeadache());

                visit.setFatigue(
                                request.getFatigue());

                visit.setBreathlessness(
                                request.getBreathlessness());

                visit.setChestPain(
                                request.getChestPain());

                visit.setVomiting(
                                request.getVomiting());

                visit.setDiarrhea(
                                request.getDiarrhea());

                visit.setDizziness(
                                request.getDizziness());

                visit.setSoreThroat(
                                request.getSoreThroat());

                visit.setBodyPain(
                                request.getBodyPain());

                // -----------------------------------------------------
                // 6. TRIAGE STATUS
                // -----------------------------------------------------

                visit.setStatus(
                                VisitStatus.TRIAGE_COMPLETED);

                // -----------------------------------------------------
                // 7. TEMPORARY VISIT NUMBER
                // -----------------------------------------------------

                visit.setVisitNumber(
                                "TEMP-VIS-" + System.nanoTime());

                // -----------------------------------------------------
                // 8. FIRST DATABASE SAVE
                // -----------------------------------------------------

                PatientVisit saved = visitRepository.save(visit);

                // -----------------------------------------------------
                // 9. GENERATE FINAL VISIT NUMBER
                // -----------------------------------------------------

                String visitNumber = String.format(
                                "VIS-%d-%06d",
                                Year.now().getValue(),
                                saved.getId());

                saved.setVisitNumber(
                                visitNumber);

                // -----------------------------------------------------
                // 10. BUILD ML REQUEST
                // -----------------------------------------------------

                MlPredictionRequest mlRequest = buildMlRequest(
                                patient,
                                request);

                // -----------------------------------------------------
                // 11. CALL FASTAPI ML SERVICE
                // -----------------------------------------------------

                MlPredictionResponse mlResponse = mlPredictionService.predict(
                                mlRequest);

                // -----------------------------------------------------
                // 12. SAVE ML RISK RESULT
                // -----------------------------------------------------

                if (mlResponse != null
                                && mlResponse.getRisk() != null) {

                        saved.setPredictedRiskLevel(
                                        mlResponse
                                                        .getRisk()
                                                        .getLevel());

                        saved.setRiskConfidence(
                                        mlResponse
                                                        .getRisk()
                                                        .getConfidence());
                }

                // -----------------------------------------------------
                // 13. SAVE TOP-3 PREDICTIONS
                // -----------------------------------------------------

                if (mlResponse != null
                                && mlResponse.getTopPredictions() != null) {

                        List<MlPredictionResponse.TopPrediction> predictions = mlResponse.getTopPredictions();

                        // Prediction #1

                        if (predictions.size() > 0) {

                                saved.setPrediction1(
                                                predictions
                                                                .get(0)
                                                                .getCondition());

                                saved.setPrediction1Probability(
                                                predictions
                                                                .get(0)
                                                                .getProbability());
                        }

                        // Prediction #2

                        if (predictions.size() > 1) {

                                saved.setPrediction2(
                                                predictions
                                                                .get(1)
                                                                .getCondition());

                                saved.setPrediction2Probability(
                                                predictions
                                                                .get(1)
                                                                .getProbability());
                        }

                        // Prediction #3

                        if (predictions.size() > 2) {

                                saved.setPrediction3(
                                                predictions
                                                                .get(2)
                                                                .getCondition());

                                saved.setPrediction3Probability(
                                                predictions
                                                                .get(2)
                                                                .getProbability());
                        }
                }

                // -----------------------------------------------------
                // 14. ML PREDICTION TIME
                // -----------------------------------------------------

                saved.setMlPredictionTime(
                                LocalDateTime.now());

                saved.setStatus(
                                VisitStatus.WAITING_FOR_DOCTOR);

                saved.setWaitingForDoctorAt(
                                LocalDateTime.now());

                saved = visitRepository.save(saved);

                // -----------------------------------------------------
                // 16. NOTIFY NURSE & DOCTORS
                // -----------------------------------------------------

                try {
                        User currentUser = facilityAccessService.getCurrentUser();
                        if (currentUser != null) {
                                String riskLabel = saved.getPredictedRiskLevel() != null ? saved.getPredictedRiskLevel().toString() : "MODERATE";
                                notificationService.createNotification(
                                                currentUser,
                                                "TRIAGE_COMPLETED",
                                                "Triage Recorded (" + riskLabel + ")",
                                                "Visit " + saved.getVisitNumber() + " registered for " + patient.getFullName() + " with ML Risk: " + riskLabel,
                                                "TRIAGE",
                                                saved.getId());
                        }

                        List<Staff> facilityDoctors = staffRepository.findByFacilityIdAndStatus(
                                        facility.getId(),
                                        StaffStatus.ACTIVE);

                        for (Staff doc : facilityDoctors) {
                                List<User> docUsers = userRepository.findByStaffId(doc.getId());
                                for (User docUser : docUsers) {
                                        if (docUser.isEnabled() && (docUser.getRole() == Role.PHC_DOCTOR || docUser.getRole() == Role.GH_DOCTOR)) {
                                                String riskLabel = saved.getPredictedRiskLevel() != null ? saved.getPredictedRiskLevel().toString() : "MODERATE";
                                                notificationService.createNotification(
                                                                docUser,
                                                                "PRIORITY_PATIENT",
                                                                "🚨 New Patient in Queue (" + riskLabel + ")",
                                                                "Patient " + patient.getFullName() + " (Visit " + saved.getVisitNumber() + ") is waiting for consultation.",
                                                                "TRIAGE",
                                                                saved.getId());
                                        }
                                }
                        }
                } catch (Exception e) {
                        // Non-blocking notification dispatch
                }

                // -----------------------------------------------------
                // 17. RETURN RESPONSE
                // -----------------------------------------------------

                return mapToResponse(saved);
        }

        // =========================================================
        // BUILD ML REQUEST
        // =========================================================

        private MlPredictionRequest buildMlRequest(
                        Patient patient,
                        TriageRequest request) {

                MlPredictionRequest mlRequest = new MlPredictionRequest();

                // -----------------------------------------------------
                // AGE
                // -----------------------------------------------------

                int age = calculateAge(
                                patient.getDateOfBirth());

                mlRequest.setAge(age);

                // -----------------------------------------------------
                // GENDER
                // -----------------------------------------------------

                mlRequest.setGender(
                                patient
                                                .getGender()
                                                .name());

                // -----------------------------------------------------
                // VITAL SIGNS
                // -----------------------------------------------------

                mlRequest.setTemperature(
                                request.getTemperature());

                mlRequest.setSystolic_bp(
                                request.getSystolicBp());

                mlRequest.setDiastolic_bp(
                                request.getDiastolicBp());

                mlRequest.setHeart_rate(
                                request.getHeartRate());

                mlRequest.setRespiratory_rate(
                                request.getRespiratoryRate());

                mlRequest.setOxygen_saturation(
                                request.getOxygenSaturation());

                // -----------------------------------------------------
                // PATIENT MEDICAL CONDITIONS
                //
                // boolean → ML integer
                //
                // false = 0
                // true = 1
                // -----------------------------------------------------

                mlRequest.setDiabetes(
                                patient.isDiabetes()
                                                ? 1
                                                : 0);

                mlRequest.setHypertension(
                                patient.isHypertension()
                                                ? 1
                                                : 0);

                mlRequest.setAsthma(
                                patient.isAsthma()
                                                ? 1
                                                : 0);

                mlRequest.setHeart_disease(
                                patient.isHeartDisease()
                                                ? 1
                                                : 0);

                // -----------------------------------------------------
                // CURRENT STRUCTURED SYMPTOMS
                // -----------------------------------------------------

                mlRequest.setFever(
                                request.getFever());

                mlRequest.setCough(
                                request.getCough());

                mlRequest.setHeadache(
                                request.getHeadache());

                mlRequest.setFatigue(
                                request.getFatigue());

                mlRequest.setBreathlessness(
                                request.getBreathlessness());

                mlRequest.setChest_pain(
                                request.getChestPain());

                mlRequest.setVomiting(
                                request.getVomiting());

                mlRequest.setDiarrhea(
                                request.getDiarrhea());

                mlRequest.setDizziness(
                                request.getDizziness());

                mlRequest.setSore_throat(
                                request.getSoreThroat());

                mlRequest.setBody_pain(
                                request.getBodyPain());

                return mlRequest;
        }

        // =========================================================
        // CALCULATE AGE FROM DATE OF BIRTH
        // =========================================================

        private int calculateAge(
                        LocalDate dateOfBirth) {

                if (dateOfBirth == null) {

                        throw new IllegalArgumentException(
                                        "Patient date of birth is required for ML prediction");
                }

                return Period
                                .between(
                                                dateOfBirth,
                                                LocalDate.now())
                                .getYears();
        }

        // =========================================================
        // GET ALL VISITS
        // =========================================================

        public List<TriageResponse> getAllVisits() {

                return visitRepository
                                .findAll()
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =========================================================
        // GET VISIT BY ID
        // =========================================================

        public TriageResponse getVisitById(
                        Long id) {

                PatientVisit visit = visitRepository
                                .findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Visit not found with id: "
                                                                + id));

                return mapToResponse(visit);
        }

        // =========================================================
        // GET VISIT BY NUMBER
        // =========================================================

        public TriageResponse getVisitByNumber(
                        String visitNumber) {

                PatientVisit visit = visitRepository
                                .findByVisitNumber(visitNumber)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Visit not found: "
                                                                + visitNumber));

                return mapToResponse(visit);
        }

        // =========================================================
        // GET PATIENT VISITS
        // =========================================================

        public List<TriageResponse> getPatientVisits(
                        Long patientId) {

                if (!patientRepository.existsById(patientId)) {

                        throw new ResourceNotFoundException(
                                        "Patient not found with id: "
                                                        + patientId);
                }

                return visitRepository
                                .findByPatientIdOrderByVisitTimeDesc(
                                                patientId)
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =========================================================
        // GET GLOBAL PATIENT PRIORITY QUEUE
        // =========================================================

        public List<TriageResponse> getPriorityQueue() {

                return visitRepository
                                .findAllByPriority()
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =========================================================
        // GET FACILITY PATIENT PRIORITY QUEUE
        // =========================================================

        public List<TriageResponse> getFacilityPriorityQueue(
                        Long facilityId) {

                // Check whether facility exists
                if (!facilityRepository.existsById(facilityId)) {

                        throw new ResourceNotFoundException(
                                        "Facility not found with id: "
                                                        + facilityId);
                }

                return visitRepository
                                .findByFacilityIdOrderByPriority(
                                                facilityId)
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =========================================================
        // DOCTOR ACCEPT PATIENT
        // =========================================================

        @Transactional
        public TriageResponse acceptPatient(
                        Long visitId,
                        DoctorAcceptRequest request) {

                // -----------------------------------------------------
                // 1. FIND VISIT
                // -----------------------------------------------------

                PatientVisit visit = visitRepository
                                .findById(visitId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Visit not found with id: "
                                                                + visitId));

                // -----------------------------------------------------
                // 2. CHECK PATIENT IS WAITING
                // -----------------------------------------------------

                if (visit.getStatus() != VisitStatus.WAITING_FOR_DOCTOR) {

                        throw new IllegalStateException(
                                        "Patient is not waiting for a doctor. "
                                                        + "Current status: "
                                                        + visit.getStatus());
                }

                // -----------------------------------------------------
                // 3. FIND DOCTOR
                // -----------------------------------------------------

                Staff doctor = staffRepository
                                .findById(request.getDoctorId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Doctor not found with id: "
                                                                + request.getDoctorId()));

                // -----------------------------------------------------
                // 4. FACILITY VALIDATION
                // -----------------------------------------------------

                if (!doctor.getFacility()
                                .getId()
                                .equals(
                                                visit.getFacility().getId())) {

                        throw new IllegalStateException(
                                        "Doctor and patient visit belong "
                                                        + "to different facilities");
                }

                // -----------------------------------------------------
                // 5. ASSIGN DOCTOR
                // -----------------------------------------------------

                visit.setDoctor(doctor);

                // -----------------------------------------------------
                // 6. START CONSULTATION
                // -----------------------------------------------------

                visit.setConsultationStartedAt(
                                LocalDateTime.now());

                visit.setStatus(
                                VisitStatus.IN_CONSULTATION);

                // -----------------------------------------------------
                // 7. SAVE
                // -----------------------------------------------------

                PatientVisit saved = visitRepository.save(visit);

                // Record doctor's response time and reward/penalty points
                doctorPerformanceService.recordPerformance(saved);

                return mapToResponse(saved);
        }

        // =========================================================
        // DOCTOR SUBMIT DIAGNOSIS
        // =========================================================

        @Transactional
        public TriageResponse diagnosePatient(
                        Long visitId,
                        DiagnosisRequest request) {

                // -----------------------------------------------------
                // 1. FIND VISIT
                // -----------------------------------------------------

                PatientVisit visit = visitRepository
                                .findById(visitId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Visit not found with id: "
                                                                + visitId));

                // -----------------------------------------------------
                // 2. CHECK CONSULTATION STATUS
                // -----------------------------------------------------

                if (visit.getStatus() != VisitStatus.IN_CONSULTATION) {

                        throw new IllegalStateException(
                                        "Diagnosis can only be submitted "
                                                        + "when patient is IN_CONSULTATION. "
                                                        + "Current status: "
                                                        + visit.getStatus());
                }

                // -----------------------------------------------------
                // 3. CHECK DOCTOR IS ASSIGNED
                // -----------------------------------------------------

                if (visit.getDoctor() == null) {

                        throw new IllegalStateException(
                                        "No doctor is assigned to this visit");
                }

                // -----------------------------------------------------
                // 4. SAVE FINAL CLINICAL DIAGNOSIS
                // -----------------------------------------------------

                visit.setFinalDiagnosis(
                                request.getFinalDiagnosis());

                visit.setDoctorNotes(
                                request.getDoctorNotes());

                visit.setTreatmentPlan(
                                request.getTreatmentPlan());

                visit.setPrescription(
                                request.getPrescription());

                // -----------------------------------------------------
                // 5. RECORD DIAGNOSIS TIME
                // -----------------------------------------------------

                visit.setDiagnosedAt(
                                LocalDateTime.now());

                // -----------------------------------------------------
                // 6. UPDATE STATUS
                // -----------------------------------------------------

                visit.setStatus(
                                VisitStatus.DIAGNOSED);

                // -----------------------------------------------------
                // 7. SAVE
                // -----------------------------------------------------

                PatientVisit saved = visitRepository.save(visit);

                // -----------------------------------------------------
                // 8. RETURN
                // -----------------------------------------------------

                return mapToResponse(saved);
        }

        // =========================================================
        // COMPLETE PATIENT TREATMENT
        // =========================================================

        @Transactional
        public TriageResponse completeTreatment(Long visitId) {

                // 1. Find visit
                PatientVisit visit = visitRepository
                                .findById(visitId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Visit not found with id: " + visitId));

                // 2. Patient must already be diagnosed
                if (visit.getStatus() != VisitStatus.DIAGNOSED) {

                        throw new IllegalStateException(
                                        "Treatment can only be completed "
                                                        + "after diagnosis. Current status: "
                                                        + visit.getStatus());
                }

                // 3. Doctor must be assigned
                if (visit.getDoctor() == null) {

                        throw new IllegalStateException(
                                        "No doctor is assigned to this visit");
                }

                // 4. Record completion time
                visit.setTreatmentCompletedAt(
                                LocalDateTime.now());

                // 5. Change status
                visit.setStatus(
                                VisitStatus.TREATMENT_COMPLETED);

                // 6. Save
                PatientVisit saved = visitRepository.save(visit);

                return mapToResponse(saved);
        }

        // =========================================================
        // ENTITY → RESPONSE DTO
        // =========================================================
        private TriageResponse mapToResponse(
                        PatientVisit visit) {

                return new TriageResponse(

                                visit.getId(),

                                visit.getVisitNumber(),

                                visit.getPatient().getId(),

                                visit.getPatient().getPatientNumber(),

                                visit.getPatient().getFullName(),

                                visit.getFacility().getId(),

                                visit.getFacility().getFacilityName(),

                                visit.getSymptoms(),

                                visit.getTemperature(),

                                visit.getSystolicBp(),

                                visit.getDiastolicBp(),

                                visit.getHeartRate(),

                                visit.getRespiratoryRate(),

                                visit.getOxygenSaturation(),

                                visit.getWeight(),

                                visit.getHeight(),

                                visit.getNotes(),

                                visit.getVisitTime(),

                                visit.getStatus(),

                                // ML risk
                                visit.getPredictedRiskLevel(),

                                visit.getRiskConfidence(),

                                // Prediction #1
                                visit.getPrediction1(),

                                visit.getPrediction1Probability(),

                                // Prediction #2
                                visit.getPrediction2(),

                                visit.getPrediction2Probability(),

                                // Prediction #3
                                visit.getPrediction3(),

                                visit.getPrediction3Probability(),

                                visit.getMlPredictionTime(),

                                visit.getFinalDiagnosis(),
                                visit.getDoctorNotes(),
                                visit.getTreatmentPlan(),
                                visit.getPrescription());
        }
}