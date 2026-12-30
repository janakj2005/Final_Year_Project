package com.healthcare.healthcare_system.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.healthcare.healthcare_system.dto.PrescriptionItemRequest;
import com.healthcare.healthcare_system.dto.PrescriptionItemResponse;
import com.healthcare.healthcare_system.dto.PrescriptionItemUpdateRequest;
import com.healthcare.healthcare_system.entity.Medicine;
import com.healthcare.healthcare_system.entity.PatientVisit;
import com.healthcare.healthcare_system.entity.PrescriptionItem;
import com.healthcare.healthcare_system.entity.Role;
import com.healthcare.healthcare_system.entity.User;
import com.healthcare.healthcare_system.entity.VisitStatus;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.MedicineAdministrationRepository;
import com.healthcare.healthcare_system.repository.MedicineRepository;
import com.healthcare.healthcare_system.repository.PatientVisitRepository;
import com.healthcare.healthcare_system.repository.PrescriptionItemRepository;

@Service
public class PrescriptionItemService {

    private final PrescriptionItemRepository prescriptionItemRepository;
    private final PatientVisitRepository visitRepository;
    private final MedicineRepository medicineRepository;
    private final MedicineAdministrationRepository administrationRepository;
    private final FacilityAccessService facilityAccessService;

    public PrescriptionItemService(
            PrescriptionItemRepository prescriptionItemRepository,
            PatientVisitRepository visitRepository,
            MedicineRepository medicineRepository,
            MedicineAdministrationRepository administrationRepository,
            FacilityAccessService facilityAccessService) {

        this.prescriptionItemRepository = prescriptionItemRepository;
        this.visitRepository = visitRepository;
        this.medicineRepository = medicineRepository;
        this.administrationRepository = administrationRepository;
        this.facilityAccessService = facilityAccessService;
    }

    // =========================================================
    // CREATE PRESCRIPTION ITEM
    // =========================================================

    @Transactional
    public PrescriptionItemResponse createPrescription(
            PrescriptionItemRequest request) {

        PatientVisit visit = visitRepository
                .findById(request.getVisitId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Visit not found with id: "
                                        + request.getVisitId()));

        // -----------------------------------------------------
        // VISIT STATUS CHECK
        // -----------------------------------------------------

        if (visit.getStatus() != VisitStatus.IN_CONSULTATION
                && visit.getStatus() != VisitStatus.DIAGNOSED) {

            throw new IllegalStateException(
                    "Prescription can only be created when "
                            + "the visit is IN_CONSULTATION or DIAGNOSED. "
                            + "Current status: "
                            + visit.getStatus());
        }

        // -----------------------------------------------------
        // FACILITY ACCESS CHECK
        // -----------------------------------------------------

        facilityAccessService.validateFacilityAccess(
                visit.getFacility().getId());

        // -----------------------------------------------------
        // MEDICINE CHECK
        // -----------------------------------------------------

        Medicine medicine = medicineRepository
                .findById(request.getMedicineId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Medicine not found with id: "
                                        + request.getMedicineId()));

        // -----------------------------------------------------
        // ACTIVE MEDICINE CHECK
        // -----------------------------------------------------

        if (!medicine.getActive()) {

            throw new IllegalStateException(
                    "Cannot prescribe an inactive medicine");
        }

        // -----------------------------------------------------
        // DUPLICATE PRESCRIPTION CHECK
        // -----------------------------------------------------

        boolean alreadyPrescribed =
                prescriptionItemRepository
                        .existsByVisitIdAndMedicineId(
                                visit.getId(),
                                medicine.getId());

        if (alreadyPrescribed) {

            throw new IllegalStateException(
                    "Medicine "
                            + medicine.getMedicineName()
                            + " is already prescribed for visit "
                            + visit.getVisitNumber());
        }

        // -----------------------------------------------------
        // CREATE PRESCRIPTION
        // -----------------------------------------------------

        PrescriptionItem prescription =
                new PrescriptionItem();

        prescription.setVisit(visit);
        prescription.setMedicine(medicine);

        prescription.setDosage(
                request.getDosage());

        prescription.setFrequency(
                request.getFrequency());

        prescription.setDurationDays(
                request.getDurationDays());

        prescription.setQuantityPrescribed(
                request.getQuantityPrescribed());

        prescription.setInstructions(
                request.getInstructions());

        PrescriptionItem saved =
                prescriptionItemRepository
                        .save(prescription);

        return mapToResponse(saved);
    }

    // =========================================================
    // GET VISIT PRESCRIPTIONS
    // =========================================================

    public List<PrescriptionItemResponse>
            getVisitPrescriptions(Long visitId) {

        PatientVisit visit = visitRepository
                .findById(visitId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Visit not found with id: "
                                        + visitId));

        // -----------------------------------------------------
        // FACILITY ACCESS CHECK
        // -----------------------------------------------------

        facilityAccessService.validateFacilityAccess(
                visit.getFacility().getId());

        return prescriptionItemRepository
                .findByVisitIdOrderByPrescribedAtDesc(
                        visitId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // =========================================================
    // GET PATIENT PRESCRIPTION HISTORY
    // =========================================================

    public List<PrescriptionItemResponse>
            getPatientPrescriptionHistory(
                    Long patientId) {

        // -----------------------------------------------------
        // GET CURRENT USER
        // -----------------------------------------------------

        User currentUser =
                facilityAccessService.getCurrentUser();

        Role role = currentUser.getRole();

        // -----------------------------------------------------
        // STATE HEAD -> ALL FACILITIES
        // -----------------------------------------------------

        if (role == Role.STATE_HEAD) {

            return prescriptionItemRepository
                    .findByVisitPatientIdOrderByPrescribedAtDesc(
                            patientId)
                    .stream()
                    .map(this::mapToResponse)
                    .toList();
        }

        // -----------------------------------------------------
        // VALIDATE STAFF + FACILITY
        // -----------------------------------------------------

        if (currentUser.getStaff() == null
                || currentUser.getStaff().getFacility() == null) {

            throw new IllegalStateException(
                    "Logged-in user is not linked "
                            + "to a valid facility");
        }

        // -----------------------------------------------------
        // REGIONAL HEAD -> SAME DISTRICT
        // -----------------------------------------------------

        if (role == Role.REGIONAL_HEAD) {

            String district =
                    currentUser
                            .getStaff()
                            .getFacility()
                            .getDistrict();

            if (district == null
                    || district.isBlank()) {

                throw new IllegalStateException(
                        "Regional head is not linked "
                                + "to a valid district");
            }

            return prescriptionItemRepository
                    .findByVisitPatientIdAndVisitFacilityDistrictIgnoreCaseOrderByPrescribedAtDesc(
                            patientId,
                            district)
                    .stream()
                    .map(this::mapToResponse)
                    .toList();
        }

        // -----------------------------------------------------
        // FACILITY-LEVEL USERS -> OWN FACILITY
        // -----------------------------------------------------

        Long facilityId =
                currentUser
                        .getStaff()
                        .getFacility()
                        .getId();

        return prescriptionItemRepository
                .findByVisitPatientIdAndVisitFacilityIdOrderByPrescribedAtDesc(
                        patientId,
                        facilityId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // =========================================================
    // MAP ENTITY -> RESPONSE
    // =========================================================

    private PrescriptionItemResponse mapToResponse(
            PrescriptionItem prescription) {

        PatientVisit visit =
                prescription.getVisit();

        Medicine medicine =
                prescription.getMedicine();

        PrescriptionItemResponse response =
                new PrescriptionItemResponse();

        response.setPrescriptionItemId(
                prescription.getId());

        response.setVisitId(
                visit.getId());

        response.setVisitNumber(
                visit.getVisitNumber());

        response.setPatientId(
                visit.getPatient().getId());

        response.setPatientNumber(
                visit.getPatient().getPatientNumber());

        response.setPatientName(
                visit.getPatient().getFullName());

        response.setMedicineId(
                medicine.getId());

        response.setMedicineCode(
                medicine.getMedicineCode());

        response.setMedicineName(
                medicine.getMedicineName());

        response.setStrength(
                medicine.getStrength());

        response.setDosageForm(
                medicine.getDosageForm());

        response.setDosage(
                prescription.getDosage());

        response.setFrequency(
                prescription.getFrequency());

        response.setDurationDays(
                prescription.getDurationDays());

        response.setQuantityPrescribed(
                prescription.getQuantityPrescribed());

        response.setInstructions(
                prescription.getInstructions());

        response.setPrescribedAt(
                prescription.getPrescribedAt());

        // -----------------------------------------------------
        // DISPENSING INFORMATION
        // -----------------------------------------------------

        Long dispensed =
                administrationRepository
                        .getTotalDispensedQuantity(
                                prescription.getId());

        long remaining =
                prescription.getQuantityPrescribed()
                        - dispensed;

        response.setQuantityDispensed(
                dispensed);

        response.setQuantityRemaining(
                Math.max(remaining, 0));

        if (dispensed == 0) {

            response.setDispensingStatus(
                    "NOT_DISPENSED");

        } else if (remaining > 0) {

            response.setDispensingStatus(
                    "PARTIALLY_DISPENSED");

        } else {

            response.setDispensingStatus(
                    "FULLY_DISPENSED");
        }

        return response;
    }

    // =========================================================
    // UPDATE PRESCRIPTION ITEM
    // =========================================================

    @Transactional
    public PrescriptionItemResponse updatePrescription(
            Long prescriptionItemId,
            PrescriptionItemUpdateRequest request) {

        PrescriptionItem prescription =
                prescriptionItemRepository
                        .findById(prescriptionItemId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Prescription item not found with id: "
                                                + prescriptionItemId));

        PatientVisit visit =
                prescription.getVisit();

        // -----------------------------------------------------
        // FACILITY ACCESS CHECK
        // -----------------------------------------------------

        facilityAccessService.validateFacilityAccess(
                visit.getFacility().getId());

        // -----------------------------------------------------
        // VISIT STATUS CHECK
        // -----------------------------------------------------

        if (visit.getStatus() != VisitStatus.IN_CONSULTATION
                && visit.getStatus() != VisitStatus.DIAGNOSED) {

            throw new IllegalStateException(
                    "Prescription can only be updated when "
                            + "the visit is IN_CONSULTATION or DIAGNOSED. "
                            + "Current status: "
                            + visit.getStatus());
        }

        // -----------------------------------------------------
        // ALREADY DISPENSED QUANTITY CHECK
        // -----------------------------------------------------

        Long alreadyDispensed =
                administrationRepository
                        .getTotalDispensedQuantity(
                                prescription.getId());

        if (request.getQuantityPrescribed()
                < alreadyDispensed) {

            throw new IllegalStateException(
                    "Prescribed quantity cannot be less than "
                            + "the quantity already dispensed. "
                            + "Already dispensed: "
                            + alreadyDispensed);
        }

        // -----------------------------------------------------
        // UPDATE PRESCRIPTION
        // -----------------------------------------------------

        prescription.setDosage(
                request.getDosage());

        prescription.setFrequency(
                request.getFrequency());

        prescription.setDurationDays(
                request.getDurationDays());

        prescription.setQuantityPrescribed(
                request.getQuantityPrescribed());

        prescription.setInstructions(
                request.getInstructions());

        PrescriptionItem saved =
                prescriptionItemRepository
                        .save(prescription);

        return mapToResponse(saved);
    }
}