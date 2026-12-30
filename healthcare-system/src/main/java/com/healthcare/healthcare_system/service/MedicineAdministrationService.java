package com.healthcare.healthcare_system.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.healthcare.healthcare_system.dto.MedicineAdministrationRequest;
import com.healthcare.healthcare_system.dto.MedicineAdministrationResponse;
import com.healthcare.healthcare_system.entity.InventoryTransactionType;
import com.healthcare.healthcare_system.entity.MedicineAdministration;
import com.healthcare.healthcare_system.entity.MedicineInventory;
import com.healthcare.healthcare_system.entity.MedicineInventoryTransaction;
import com.healthcare.healthcare_system.entity.PatientVisit;
import com.healthcare.healthcare_system.entity.PrescriptionItem;
import com.healthcare.healthcare_system.entity.Role;
import com.healthcare.healthcare_system.entity.User;
import com.healthcare.healthcare_system.entity.VisitStatus;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.MedicineAdministrationRepository;
import com.healthcare.healthcare_system.repository.MedicineInventoryRepository;
import com.healthcare.healthcare_system.repository.MedicineInventoryTransactionRepository;
import com.healthcare.healthcare_system.repository.PatientVisitRepository;
import com.healthcare.healthcare_system.repository.PrescriptionItemRepository;

@Service
public class MedicineAdministrationService {

    private final MedicineAdministrationRepository administrationRepository;
    private final MedicineInventoryRepository inventoryRepository;
    private final MedicineInventoryTransactionRepository transactionRepository;
    private final PatientVisitRepository visitRepository;
    private final PrescriptionItemRepository prescriptionItemRepository;
    private final FacilityAccessService facilityAccessService;

    public MedicineAdministrationService(
            MedicineAdministrationRepository administrationRepository,
            MedicineInventoryRepository inventoryRepository,
            MedicineInventoryTransactionRepository transactionRepository,
            PatientVisitRepository visitRepository,
            PrescriptionItemRepository prescriptionItemRepository,
            FacilityAccessService facilityAccessService) {

        this.administrationRepository =
                administrationRepository;

        this.inventoryRepository =
                inventoryRepository;

        this.transactionRepository =
                transactionRepository;

        this.visitRepository =
                visitRepository;

        this.prescriptionItemRepository =
                prescriptionItemRepository;

        this.facilityAccessService =
                facilityAccessService;
    }

    // =========================================================
    // ADMINISTER MEDICINE
    // =========================================================

    @Transactional
    public MedicineAdministrationResponse administerMedicine(
            MedicineAdministrationRequest request) {

        // -----------------------------------------------------
        // VISIT CHECK
        // -----------------------------------------------------

        PatientVisit visit = visitRepository
                .findById(request.getVisitId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Visit not found with id: "
                                        + request.getVisitId()));

        // -----------------------------------------------------
        // FACILITY ACCESS CHECK
        // -----------------------------------------------------

        facilityAccessService.validateFacilityAccess(
                visit.getFacility().getId());

        // -----------------------------------------------------
        // VISIT STATUS CHECK
        // -----------------------------------------------------

        if (visit.getStatus() != VisitStatus.IN_CONSULTATION
                && visit.getStatus() != VisitStatus.DIAGNOSED
                && visit.getStatus() != VisitStatus.TREATMENT_COMPLETED) {

            throw new IllegalStateException(
                    "Medicine can only be dispensed when the visit is "
                            + "IN_CONSULTATION, DIAGNOSED or "
                            + "TREATMENT_COMPLETED. Current status: "
                            + visit.getStatus());
        }

        // -----------------------------------------------------
        // INVENTORY CHECK
        // -----------------------------------------------------

        MedicineInventory inventory =
                inventoryRepository
                        .findById(
                                request.getInventoryId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Inventory not found with id: "
                                                + request.getInventoryId()));

        // -----------------------------------------------------
        // INVENTORY MUST BELONG TO VISIT FACILITY
        // -----------------------------------------------------

        if (!visit.getFacility().getId()
                .equals(
                        inventory
                                .getFacility()
                                .getId())) {

            throw new IllegalStateException(
                    "Medicine inventory does not belong to "
                            + "the patient's visit facility");
        }

        // -----------------------------------------------------
        // PRESCRIPTION CHECK (IF ATTACHED)
        // -----------------------------------------------------

        PrescriptionItem prescription = null;

        if (request.getPrescriptionItemId() != null) {
            prescription = prescriptionItemRepository
                    .findById(request.getPrescriptionItemId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Prescription item not found with id: "
                                            + request.getPrescriptionItemId()));

            if (!prescription.getVisit().getId().equals(visit.getId())) {
                throw new IllegalStateException(
                        "Prescription does not belong to this patient visit");
            }

            if (!prescription.getMedicine().getId().equals(inventory.getMedicine().getId())) {
                throw new IllegalStateException(
                        "Selected inventory does not match the prescribed medicine");
            }

            Long alreadyDispensed = administrationRepository
                    .getTotalDispensedQuantity(prescription.getId());
            if (alreadyDispensed == null) alreadyDispensed = 0L;

            long requestedQuantity = request.getQuantity();
            long prescribedQuantity = prescription.getQuantityPrescribed() != null ? prescription.getQuantityPrescribed() : 100L;

            if (alreadyDispensed + requestedQuantity > prescribedQuantity) {
                long remainingQuantity = prescribedQuantity - alreadyDispensed;
                throw new IllegalStateException(
                        "Cannot dispense more than prescribed quantity. Prescribed: "
                                + prescribedQuantity
                                + ", already dispensed: "
                                + alreadyDispensed
                                + ", remaining: "
                                + remainingQuantity
                                + ", requested: "
                                + requestedQuantity);
            }
        }

        // -----------------------------------------------------
        // EXPIRY CHECK
        // -----------------------------------------------------

        if (inventory
                .getExpiryDate()
                .isBefore(LocalDate.now())) {

            throw new IllegalStateException(
                    "Cannot administer medicine "
                            + "from an expired batch");
        }

        // -----------------------------------------------------
        // STOCK CHECK
        // -----------------------------------------------------

        if (inventory.getQuantity()
                < request.getQuantity()) {

            throw new IllegalStateException(
                    "Insufficient medicine stock. Available: "
                            + inventory.getQuantity()
                            + ", requested: "
                            + request.getQuantity());
        }

        // -----------------------------------------------------
        // REDUCE INVENTORY
        // -----------------------------------------------------

        int quantityBefore =
                inventory.getQuantity();

        int quantityAfter =
                quantityBefore
                        - request.getQuantity();

        inventory.setQuantity(
                quantityAfter);

        MedicineInventory savedInventory =
                inventoryRepository
                        .save(inventory);

        // -----------------------------------------------------
        // SAVE MEDICINE ADMINISTRATION
        // -----------------------------------------------------

        MedicineAdministration administration =
                new MedicineAdministration();

        administration.setVisit(
                visit);

        administration.setPrescriptionItem(
                prescription);

        administration.setInventory(
                savedInventory);

        administration.setQuantity(
                request.getQuantity());

        administration.setDosage(
                request.getDosage());

        administration.setInstructions(
                request.getInstructions());

        MedicineAdministration savedAdministration =
                administrationRepository
                        .save(administration);

        // -----------------------------------------------------
        // RECORD STOCK-OUT TRANSACTION
        // -----------------------------------------------------

        MedicineInventoryTransaction transaction =
                new MedicineInventoryTransaction();

        transaction.setInventory(
                savedInventory);

        transaction.setTransactionType(
                InventoryTransactionType.STOCK_OUT);

        transaction.setQuantity(
                request.getQuantity());

        transaction.setQuantityBefore(
                quantityBefore);

        transaction.setQuantityAfter(
                quantityAfter);

        transaction.setRemarks(
                "Medicine dispensed for prescription #"
                        + prescription.getId()
                        + " to patient "
                        + visit.getPatient()
                                .getPatientNumber()
                        + " during visit "
                        + visit.getVisitNumber());

        transactionRepository.save(
                transaction);

        return mapToResponse(
                savedAdministration);
    }

    // =========================================================
    // GET MEDICINES ADMINISTERED DURING VISIT
    // =========================================================

    public List<MedicineAdministrationResponse>
            getVisitMedicineHistory(
                    Long visitId) {

        // -----------------------------------------------------
        // VISIT CHECK
        // -----------------------------------------------------

        PatientVisit visit =
                visitRepository
                        .findById(visitId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Visit not found with id: "
                                                + visitId));

        // -----------------------------------------------------
        // FACILITY ACCESS CHECK
        // -----------------------------------------------------

        facilityAccessService
                .validateFacilityAccess(
                        visit.getFacility().getId());

        return administrationRepository
                .findByVisitIdOrderByAdministeredAtDesc(
                        visitId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // =========================================================
    // GET PATIENT MEDICINE HISTORY
    // =========================================================

    public List<MedicineAdministrationResponse>
            getPatientMedicineHistory(
                    Long patientId) {

        // -----------------------------------------------------
        // GET CURRENT USER
        // -----------------------------------------------------

        User currentUser =
                facilityAccessService
                        .getCurrentUser();

        Role role =
                currentUser.getRole();

        // -----------------------------------------------------
        // STATE HEAD -> COMPLETE HISTORY
        // -----------------------------------------------------

        if (role == Role.STATE_HEAD) {

            return administrationRepository
                    .findByVisitPatientIdOrderByAdministeredAtDesc(
                            patientId)
                    .stream()
                    .map(this::mapToResponse)
                    .toList();
        }

        // -----------------------------------------------------
        // VALIDATE STAFF + FACILITY
        // -----------------------------------------------------

        if (currentUser.getStaff() == null
                || currentUser
                        .getStaff()
                        .getFacility() == null) {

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

            return administrationRepository
                    .findByVisitPatientIdAndVisitFacilityDistrictIgnoreCaseOrderByAdministeredAtDesc(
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

        return administrationRepository
                .findByVisitPatientIdAndVisitFacilityIdOrderByAdministeredAtDesc(
                        patientId,
                        facilityId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // =========================================================
    // MAP ENTITY -> RESPONSE
    // =========================================================

    private MedicineAdministrationResponse mapToResponse(
            MedicineAdministration administration) {

        PatientVisit visit =
                administration.getVisit();

        MedicineInventory inventory =
                administration.getInventory();

        MedicineAdministrationResponse response =
                new MedicineAdministrationResponse();

        if (administration
                .getPrescriptionItem() != null) {

            response.setPrescriptionItemId(
                    administration
                            .getPrescriptionItem()
                            .getId());
        }

        response.setAdministrationId(
                administration.getId());

        response.setVisitId(
                visit.getId());

        response.setVisitNumber(
                visit.getVisitNumber());

        response.setPatientId(
                visit.getPatient().getId());

        response.setPatientNumber(
                visit.getPatient()
                        .getPatientNumber());

        response.setPatientName(
                visit.getPatient()
                        .getFullName());

        response.setFacilityId(
                visit.getFacility().getId());

        response.setFacilityName(
                visit.getFacility()
                        .getFacilityName());

        response.setInventoryId(
                inventory.getId());

        response.setMedicineId(
                inventory.getMedicine().getId());

        response.setMedicineCode(
                inventory.getMedicine()
                        .getMedicineCode());

        response.setMedicineName(
                inventory.getMedicine()
                        .getMedicineName());

        response.setStrength(
                inventory.getMedicine()
                        .getStrength());

        response.setDosageForm(
                inventory.getMedicine()
                        .getDosageForm());

        response.setBatchNumber(
                inventory.getBatchNumber());

        response.setQuantity(
                administration.getQuantity());

        response.setDosage(
                administration.getDosage());

        response.setInstructions(
                administration.getInstructions());

        response.setAdministeredAt(
                administration.getAdministeredAt());

        return response;
    }
}