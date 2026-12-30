package com.healthcare.healthcare_system.service;

import java.time.Year;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.healthcare.healthcare_system.dto.DiagnosisRequest;

import com.healthcare.healthcare_system.exception.DuplicateResourceException;
import com.healthcare.healthcare_system.entity.Staff;
import com.healthcare.healthcare_system.repository.StaffRepository;

import com.healthcare.healthcare_system.dto.TriageResponse;
import com.healthcare.healthcare_system.entity.PatientVisit;
import com.healthcare.healthcare_system.entity.Referral;
import com.healthcare.healthcare_system.entity.ReferralStatus;
import com.healthcare.healthcare_system.entity.VisitStatus;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.PatientVisitRepository;
import com.healthcare.healthcare_system.repository.ReferralRepository;
import com.healthcare.healthcare_system.entity.StaffStatus;
import com.healthcare.healthcare_system.entity.User;
import java.util.List;

@Service
public class DoctorService {

        private final ReferralRepository referralRepository;
        private final PatientVisitRepository visitRepository;
        private final DoctorPerformanceService doctorPerformanceService;
        private final StaffRepository staffRepository;
        private final FacilityAccessService facilityAccessService;

        public DoctorService(
                        ReferralRepository referralRepository,
                        PatientVisitRepository visitRepository,
                        DoctorPerformanceService doctorPerformanceService,
                        StaffRepository staffRepository,
                        FacilityAccessService facilityAccessService) {

                this.referralRepository = referralRepository;
                this.visitRepository = visitRepository;
                this.doctorPerformanceService = doctorPerformanceService;
                this.staffRepository = staffRepository;
                this.facilityAccessService = facilityAccessService;
        }

        // =========================================================
        // CREATE GH VISIT FROM REFERRAL
        // =========================================================

        @Transactional
        public TriageResponse createGhVisitFromReferral(
                        Long referralId) {

                Referral referral = referralRepository
                                .findById(referralId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Referral not found with id: "
                                                                + referralId));

                if (visitRepository
                                .existsBySourceReferralId(referralId)) {

                        throw new DuplicateResourceException(
                                        "A GH visit has already been created "
                                                        + "for referral: "
                                                        + referral.getReferralNumber());
                }

                // Referral must be completed
                if (referral.getStatus() != ReferralStatus.COMPLETED) {

                        throw new IllegalStateException(
                                        "GH visit can only be created from "
                                                        + "a COMPLETED referral. "
                                                        + "Current status: "
                                                        + referral.getStatus());
                }

                // Receiving doctor must already be assigned
                if (referral.getReceivingDoctor() == null) {

                        throw new IllegalStateException(
                                        "Referral does not have a receiving doctor");
                }

                PatientVisit sourceVisit = referral.getVisit();

                PatientVisit ghVisit = new PatientVisit();

                ghVisit.setSourceReferral(referral);

                // =====================================================
                // PATIENT
                // =====================================================

                ghVisit.setPatient(
                                referral.getPatient());

                // =====================================================
                // GOVERNMENT HOSPITAL
                // =====================================================

                ghVisit.setFacility(
                                referral.getDestinationFacility());

                // =====================================================
                // RECEIVING GH DOCTOR
                // =====================================================

                ghVisit.setDoctor(
                                referral.getReceivingDoctor());

                // =====================================================
                // COPY VITALS FROM PHC VISIT
                // =====================================================

                ghVisit.setSymptoms(
                                sourceVisit.getSymptoms());

                ghVisit.setTemperature(
                                sourceVisit.getTemperature());

                ghVisit.setSystolicBp(
                                sourceVisit.getSystolicBp());

                ghVisit.setDiastolicBp(
                                sourceVisit.getDiastolicBp());

                ghVisit.setHeartRate(
                                sourceVisit.getHeartRate());

                ghVisit.setRespiratoryRate(
                                sourceVisit.getRespiratoryRate());

                ghVisit.setOxygenSaturation(
                                sourceVisit.getOxygenSaturation());

                ghVisit.setWeight(
                                sourceVisit.getWeight());

                ghVisit.setHeight(
                                sourceVisit.getHeight());

                // =====================================================
                // NOTES
                // =====================================================

                String notes = "GH visit created from referral "
                                + referral.getReferralNumber();

                if (referral.getClinicalSummary() != null
                                && !referral.getClinicalSummary().isBlank()) {

                        notes = notes
                                        + ". "
                                        + referral.getClinicalSummary();
                }

                ghVisit.setNotes(notes);

                // =====================================================
                // COPY ML RISK INFORMATION
                // =====================================================

                ghVisit.setPredictedRiskLevel(
                                sourceVisit.getPredictedRiskLevel());

                ghVisit.setRiskConfidence(
                                sourceVisit.getRiskConfidence());

                ghVisit.setPrediction1(
                                sourceVisit.getPrediction1());

                ghVisit.setPrediction1Probability(
                                sourceVisit.getPrediction1Probability());

                ghVisit.setPrediction2(
                                sourceVisit.getPrediction2());

                ghVisit.setPrediction2Probability(
                                sourceVisit.getPrediction2Probability());

                ghVisit.setPrediction3(
                                sourceVisit.getPrediction3());

                ghVisit.setPrediction3Probability(
                                sourceVisit.getPrediction3Probability());

                ghVisit.setMlPredictionTime(
                                sourceVisit.getMlPredictionTime());

                // =====================================================
                // GH VISIT STATUS
                // =====================================================

                ghVisit.setStatus(
                                VisitStatus.WAITING_FOR_DOCTOR);

                ghVisit.setWaitingForDoctorAt(
                                java.time.LocalDateTime.now());

                // Temporary number because visit_number cannot be null
                ghVisit.setVisitNumber(
                                "TEMP-GH-VIS-" + System.nanoTime());

                // =====================================================
                // SAVE FIRST TIME TO GENERATE DATABASE ID
                // =====================================================

                PatientVisit saved = visitRepository.save(ghVisit);

                // =====================================================
                // GENERATE FINAL VISIT NUMBER
                // =====================================================

                String visitNumber = String.format(
                                "VIS-%d-%06d",
                                Year.now().getValue(),
                                saved.getId());

                saved.setVisitNumber(
                                visitNumber);

                saved = visitRepository.save(saved);

                return mapToResponse(saved);
        }

        // =========================================================
        // ASSIGN DOCTOR TO VISIT
        // =========================================================

        @Transactional
        public TriageResponse assignDoctor(
                        Long visitId,
                        Long doctorId) {

                PatientVisit visit = visitRepository
                                .findById(visitId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Visit not found with id: "
                                                                + visitId));

                Staff doctor = staffRepository
                                .findById(doctorId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Doctor not found with id: "
                                                                + doctorId));

                // Visit must be waiting for a doctor
                if (visit.getStatus() != VisitStatus.WAITING_FOR_DOCTOR) {

                        throw new IllegalStateException(
                                        "Doctor can only be assigned when visit "
                                                        + "is WAITING_FOR_DOCTOR. Current status: "
                                                        + visit.getStatus());
                }

                // Doctor and patient visit must belong
                // to the same facility
                if (!doctor.getFacility()
                                .getId()
                                .equals(
                                                visit.getFacility().getId())) {

                        throw new IllegalStateException(
                                        "Doctor does not belong to the "
                                                        + "same facility as the visit");
                }

                visit.setDoctor(doctor);

                PatientVisit saved = visitRepository.save(visit);

                return mapToResponse(saved);
        }

        // =========================================================
        // START DOCTOR CONSULTATION
        // =========================================================

        @Transactional
        public TriageResponse startConsultation(
                        Long visitId) {

                PatientVisit visit = visitRepository
                                .findById(visitId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Visit not found with id: "
                                                                + visitId));

                if (visit.getStatus() != VisitStatus.WAITING_FOR_DOCTOR && visit.getStatus() != VisitStatus.TRIAGE_COMPLETED) {

                        throw new IllegalStateException(
                                        "Consultation can only start when patient "
                                                        + "is waiting for doctor. Current status: "
                                                        + visit.getStatus());
                }

                if (visit.getDoctor() == null) {
                        try {
                                User currentUser = facilityAccessService.getCurrentUser();
                                if (currentUser != null && currentUser.getStaff() != null) {
                                        visit.setDoctor(currentUser.getStaff());
                                } else {
                                        List<Staff> doctors = staffRepository.findByFacilityIdAndStatus(
                                                        visit.getFacility().getId(),
                                                        StaffStatus.ACTIVE);
                                        if (!doctors.isEmpty()) {
                                                visit.setDoctor(doctors.get(0));
                                        }
                                }
                        } catch (Exception e) {
                                List<Staff> doctors = staffRepository.findByFacilityIdAndStatus(
                                                visit.getFacility().getId(),
                                                StaffStatus.ACTIVE);
                                if (!doctors.isEmpty()) {
                                        visit.setDoctor(doctors.get(0));
                                }
                        }
                }

                visit.setStatus(
                                VisitStatus.IN_CONSULTATION);

                visit.setConsultationStartedAt(
                                java.time.LocalDateTime.now());

                PatientVisit saved = visitRepository.save(visit);

                return mapToResponse(saved);
        }

        // =========================================================
        // RECORD DIAGNOSIS
        // =========================================================

        @Transactional
        public TriageResponse diagnosePatient(
                        Long visitId,
                        DiagnosisRequest request) {

                PatientVisit visit = visitRepository
                                .findById(visitId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Visit not found with id: "
                                                                + visitId));

                if (visit.getStatus() != VisitStatus.IN_CONSULTATION) {

                        throw new IllegalStateException(
                                        "Diagnosis can only be recorded when "
                                                        + "visit is IN_CONSULTATION. "
                                                        + "Current status: "
                                                        + visit.getStatus());
                }

                if (visit.getDoctor() == null) {
                        try {
                                User currentUser = facilityAccessService.getCurrentUser();
                                if (currentUser != null && currentUser.getStaff() != null) {
                                        visit.setDoctor(currentUser.getStaff());
                                }
                        } catch (Exception e) {
                                // fallback
                        }
                }

                visit.setFinalDiagnosis(
                                request.getFinalDiagnosis());

                visit.setDoctorNotes(
                                request.getDoctorNotes());

                visit.setTreatmentPlan(
                                request.getTreatmentPlan());

                visit.setPrescription(
                                request.getPrescription());

                visit.setDiagnosedAt(
                                java.time.LocalDateTime.now());

                visit.setStatus(
                                VisitStatus.DIAGNOSED);

                PatientVisit saved = visitRepository.save(visit);

                return mapToResponse(saved);
        }

        // =========================================================
        // COMPLETE TREATMENT
        // =========================================================

        @Transactional
        public TriageResponse completeTreatment(Long visitId) {

                PatientVisit visit = visitRepository
                                .findById(visitId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Visit not found with id: " + visitId));

                if (visit.getStatus() != VisitStatus.DIAGNOSED) {

                        throw new IllegalStateException(
                                        "Treatment can only be completed when "
                                                        + "visit is DIAGNOSED. Current status: "
                                                        + visit.getStatus());
                }

                visit.setTreatmentCompletedAt(
                                java.time.LocalDateTime.now());

                visit.setStatus(
                                VisitStatus.TREATMENT_COMPLETED);

                PatientVisit saved = visitRepository.save(visit);

                // Calculate GH doctor's response time
                // and save reward/penalty points
                doctorPerformanceService.recordPerformance(saved);

                return mapToResponse(saved);
        }

        // =========================================================
        // CLOSE VISIT
        // =========================================================

        @Transactional
        public TriageResponse closeVisit(Long visitId) {

                PatientVisit visit = visitRepository
                                .findById(visitId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Visit not found with id: " + visitId));

                if (visit.getStatus() != VisitStatus.TREATMENT_COMPLETED) {

                        throw new IllegalStateException(
                                        "Visit can only be closed when treatment "
                                                        + "is completed. Current status: "
                                                        + visit.getStatus());
                }

                visit.setClosedAt(
                                java.time.LocalDateTime.now());

                visit.setStatus(
                                VisitStatus.CLOSED);

                PatientVisit saved = visitRepository.save(visit);

                return mapToResponse(saved);
        }

        // =========================================================
        // MAP PATIENT VISIT -> TRIAGE RESPONSE
        // =========================================================

        private TriageResponse mapToResponse(
                        PatientVisit visit) {

                return new TriageResponse(

                                // Basic visit information
                                visit.getId(),
                                visit.getVisitNumber(),

                                // Patient
                                visit.getPatient().getId(),
                                visit.getPatient().getPatientNumber(),
                                visit.getPatient().getFullName(),

                                // Facility
                                visit.getFacility().getId(),
                                visit.getFacility().getFacilityName(),

                                // Symptoms
                                visit.getSymptoms(),

                                // Vitals
                                visit.getTemperature(),
                                visit.getSystolicBp(),
                                visit.getDiastolicBp(),
                                visit.getHeartRate(),
                                visit.getRespiratoryRate(),
                                visit.getOxygenSaturation(),
                                visit.getWeight(),
                                visit.getHeight(),

                                // Notes
                                visit.getNotes(),

                                // Visit
                                visit.getVisitTime(),
                                visit.getStatus(),

                                // ML risk
                                visit.getPredictedRiskLevel(),
                                visit.getRiskConfidence(),

                                // Prediction 1
                                visit.getPrediction1(),
                                visit.getPrediction1Probability(),

                                // Prediction 2
                                visit.getPrediction2(),
                                visit.getPrediction2Probability(),

                                // Prediction 3
                                visit.getPrediction3(),
                                visit.getPrediction3Probability(),

                                visit.getMlPredictionTime(),

                                visit.getFinalDiagnosis(),
                                visit.getDoctorNotes(),
                                visit.getTreatmentPlan(),
                                visit.getPrescription());
        }
}