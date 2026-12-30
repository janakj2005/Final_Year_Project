package com.healthcare.healthcare_system.service;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.healthcare.healthcare_system.dto.ReferralCancelRequest;
import com.healthcare.healthcare_system.dto.ReferralRejectRequest;
import com.healthcare.healthcare_system.dto.ReferralRequest;
import com.healthcare.healthcare_system.dto.ReferralResponse;
import com.healthcare.healthcare_system.entity.Facility;
import com.healthcare.healthcare_system.entity.FacilityType;
import com.healthcare.healthcare_system.entity.PatientVisit;
import com.healthcare.healthcare_system.entity.Referral;
import com.healthcare.healthcare_system.entity.ReferralStatus;
import com.healthcare.healthcare_system.entity.RiskLevel;
import com.healthcare.healthcare_system.entity.Role;
import com.healthcare.healthcare_system.entity.Staff;
import com.healthcare.healthcare_system.entity.StaffStatus;
import com.healthcare.healthcare_system.entity.User;
import com.healthcare.healthcare_system.entity.VisitStatus;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.FacilityRepository;
import com.healthcare.healthcare_system.repository.PatientVisitRepository;
import com.healthcare.healthcare_system.repository.ReferralRepository;
import com.healthcare.healthcare_system.repository.StaffRepository;
import com.healthcare.healthcare_system.repository.UserRepository;

@Service
public class ReferralService {

        private final ReferralRepository referralRepository;
        private final PatientVisitRepository visitRepository;
        private final FacilityRepository facilityRepository;
        private final StaffRepository staffRepository;
        private final FacilityAccessService facilityAccessService;
        private final AuditLogService auditLogService;
        private final NotificationService notificationService;
        private final UserRepository userRepository;

        public ReferralService(
                        ReferralRepository referralRepository,
                        PatientVisitRepository visitRepository,
                        FacilityRepository facilityRepository,
                        StaffRepository staffRepository,
                        FacilityAccessService facilityAccessService,
                        AuditLogService auditLogService,
                        NotificationService notificationService,
                        UserRepository userRepository) {

                this.referralRepository = referralRepository;
                this.visitRepository = visitRepository;
                this.facilityRepository = facilityRepository;
                this.staffRepository = staffRepository;
                this.facilityAccessService = facilityAccessService;
                this.auditLogService = auditLogService;
                this.notificationService = notificationService;
                this.userRepository = userRepository;
        }

        // =========================================================
        // CREATE REFERRAL
        // =========================================================

        @Transactional
        public ReferralResponse createReferral(
                        ReferralRequest request) {

                System.out.println(">>> CREATE REFERRAL SERVICE REACHED <<<");

                PatientVisit visit = visitRepository
                                .findById(request.getVisitId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Visit not found with id: "
                                                                + request.getVisitId()));

                // -----------------------------------------------------
                // SOURCE FACILITY ACCESS
                // -----------------------------------------------------

                facilityAccessService.validateFacilityAccess(
                                visit.getFacility().getId());

                // -----------------------------------------------------
                // VISIT STATUS
                // -----------------------------------------------------

                if (visit.getStatus() != VisitStatus.DIAGNOSED 
                        && visit.getStatus() != VisitStatus.IN_CONSULTATION 
                        && visit.getStatus() != VisitStatus.TREATMENT_COMPLETED) {

                        throw new IllegalStateException(
                                        "Patient can only be referred during consultation or after diagnosis. "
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

                if (visit.getFinalDiagnosis() == null || visit.getFinalDiagnosis().isBlank()) {
                        visit.setFinalDiagnosis(request.getReferralReason());
                        visit.setDiagnosedAt(java.time.LocalDateTime.now());
                        if (visit.getStatus() == VisitStatus.IN_CONSULTATION) {
                                visit.setStatus(VisitStatus.DIAGNOSED);
                        }
                        visitRepository.save(visit);
                }

                // -----------------------------------------------------
                // DUPLICATE ACTIVE REFERRAL
                // -----------------------------------------------------

                if (referralRepository.existsByVisitIdAndStatus(
                                visit.getId(),
                                ReferralStatus.PENDING)) {

                        throw new IllegalStateException(
                                        "A pending referral already exists for this visit");
                }

                // -----------------------------------------------------
                // DESTINATION FACILITY
                // -----------------------------------------------------

                Facility destinationFacility = facilityRepository
                                .findById(
                                                request.getDestinationFacilityId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Destination facility not found "
                                                                + "with id: "
                                                                + request.getDestinationFacilityId()));

                Facility sourceFacility = visit.getFacility();

                if (sourceFacility.getId()
                                .equals(destinationFacility.getId())) {

                        throw new IllegalStateException(
                                        "Source and destination facilities cannot be the same");
                }

                // -----------------------------------------------------
                // PHC -> GOVERNMENT HOSPITAL VALIDATION
                // -----------------------------------------------------

                if (sourceFacility.getFacilityType() != FacilityType.PHC) {

                        throw new IllegalStateException(
                                        "Currently referrals can only originate from a PHC");
                }

                if (destinationFacility.getFacilityType() != FacilityType.GOVERNMENT_HOSPITAL) {

                        throw new IllegalStateException(
                                        "PHC patients can only be referred "
                                                        + "to a GOVERNMENT_HOSPITAL");
                }

                // -----------------------------------------------------
                // CREATE REFERRAL
                // -----------------------------------------------------

                Referral referral = new Referral();

                referral.setVisit(visit);
                referral.setPatient(visit.getPatient());

                referral.setSourceFacility(
                                sourceFacility);

                referral.setDestinationFacility(
                                destinationFacility);

                referral.setReferringDoctor(
                                visit.getDoctor());

                referral.setReferralReason(
                                request.getReferralReason());

                referral.setClinicalSummary(
                                request.getClinicalSummary());

                // -----------------------------------------------------
                // COPY ML RISK LEVEL
                // -----------------------------------------------------

                if (visit.getPredictedRiskLevel() != null) {

                        try {

                                referral.setRiskLevel(
                                                RiskLevel.valueOf(
                                                                visit.getPredictedRiskLevel()));

                        } catch (IllegalArgumentException exception) {

                                referral.setRiskLevel(null);
                        }
                }

                referral.setStatus(
                                ReferralStatus.PENDING);

                /*
                 * Temporary unique number is required because
                 * referral_number is NOT NULL + UNIQUE before
                 * database-generated ID is available.
                 */

                referral.setReferralNumber(
                                "TEMP-REF-" + System.nanoTime());

                Referral saved = referralRepository.save(referral);

                String referralNumber = String.format(
                                "REF-%d-%06d",
                                Year.now().getValue(),
                                saved.getId());

                saved.setReferralNumber(
                                referralNumber);

                // -----------------------------------------------------
                // UPDATE SOURCE VISIT
                // -----------------------------------------------------

                visit.setStatus(
                                VisitStatus.REFERRED);

                visitRepository.save(visit);

                saved = referralRepository.save(saved);

                // =====================================================
                // AUDIT LOG
                // =====================================================

                auditLogService.createAuditLog(
                                facilityAccessService.getCurrentUser(),
                                "REFERRAL_CREATED",
                                "REFERRAL",
                                saved.getId(),
                                "Referral " + saved.getReferralNumber()
                                                + " created for patient "
                                                + saved.getPatient().getFullName()
                                                + " from "
                                                + saved.getSourceFacility()
                                                                .getFacilityName()
                                                + " to "
                                                + saved.getDestinationFacility()
                                                                .getFacilityName(),
                                null);

                // =====================================================
                // NOTIFICATION
                // DESTINATION GOVERNMENT HOSPITAL DOCTORS
                // =====================================================

                List<Staff> destinationDoctors = staffRepository.findByFacilityIdAndStatus(
                                saved.getDestinationFacility().getId(),
                                StaffStatus.ACTIVE);

                for (Staff doctor : destinationDoctors) {

                        // Get User account linked to this Staff
                        List<User> doctorUsers = userRepository.findByStaffId(doctor.getId());

                        for (User doctorUser : doctorUsers) {

                                // Notify only Government Hospital doctors
                                if (doctorUser.getRole() == Role.GH_DOCTOR
                                                && doctorUser.isEnabled()) {

                                        notificationService.createNotification(
                                                        doctorUser,
                                                        "REFERRAL_CREATED",
                                                        "New Referral Received",
                                                        "Referral " + saved.getReferralNumber()
                                                                        + " for patient "
                                                                        + saved.getPatient().getFullName()
                                                                        + " requires your attention.",
                                                        "REFERRAL",
                                                        saved.getId());
                                }
                        }
                }

                return mapToResponse(saved);
        }

        // =========================================================
        // ACCEPT REFERRAL
        // DESTINATION SIDE
        // =========================================================

        @Transactional
        public ReferralResponse acceptReferral(
                        Long referralId,
                        Long doctorId) {

                Referral referral = getReferralEntity(referralId);

                // -----------------------------------------------------
                // DESTINATION FACILITY ACCESS
                // -----------------------------------------------------

                facilityAccessService.validateFacilityAccess(
                                referral.getDestinationFacility().getId());

                if (referral.getStatus() != ReferralStatus.PENDING) {

                        throw new IllegalStateException(
                                        "Only PENDING referrals can be accepted. "
                                                        + "Current status: "
                                                        + referral.getStatus());
                }

                Staff doctor = staffRepository
                                .findById(doctorId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Doctor not found with id: "
                                                                + doctorId));

                if (doctor.getStatus() != StaffStatus.ACTIVE) {

                        throw new IllegalStateException(
                                        "Doctor is not active");
                }

                // -----------------------------------------------------
                // DOCTOR MUST BELONG TO DESTINATION GH
                // -----------------------------------------------------

                if (!doctor.getFacility()
                                .getId()
                                .equals(
                                                referral
                                                                .getDestinationFacility()
                                                                .getId())) {

                        throw new IllegalStateException(
                                        "Receiving doctor does not belong "
                                                        + "to the destination facility");
                }

                if (doctor.getFacility()
                                .getFacilityType() != FacilityType.GOVERNMENT_HOSPITAL) {

                        throw new IllegalStateException(
                                        "Receiving doctor must belong "
                                                        + "to a Government Hospital");
                }

                referral.setReceivingDoctor(
                                doctor);

                referral.setStatus(
                                ReferralStatus.ACCEPTED);

                referral.setAcceptedAt(
                                LocalDateTime.now());

                Referral saved = referralRepository.save(referral);

                // =====================================================
                // AUDIT LOG
                // =====================================================

                auditLogService.createAuditLog(
                                facilityAccessService.getCurrentUser(),
                                "REFERRAL_ACCEPTED",
                                "REFERRAL",
                                saved.getId(),
                                "Referral "
                                                + saved.getReferralNumber()
                                                + " accepted by doctor "
                                                + doctor.getFullName(),
                                null);

                return mapToResponse(saved);
        }

        // =========================================================
        // REJECT REFERRAL
        // DESTINATION SIDE
        // =========================================================

        @Transactional
        public ReferralResponse rejectReferral(
                        Long referralId,
                        ReferralRejectRequest request) {

                Referral referral = getReferralEntity(referralId);

                facilityAccessService.validateFacilityAccess(
                                referral.getDestinationFacility().getId());

                if (referral.getStatus() != ReferralStatus.PENDING) {

                        throw new IllegalStateException(
                                        "Only PENDING referrals can be rejected. "
                                                        + "Current status: "
                                                        + referral.getStatus());
                }

                String rejectionReason = request.getRejectionReason().trim();

                if (rejectionReason.isBlank()) {

                        throw new IllegalArgumentException(
                                        "Rejection reason is required");
                }

                referral.setStatus(
                                ReferralStatus.REJECTED);

                referral.setRejectionReason(
                                rejectionReason);

                referral.setRejectedAt(
                                LocalDateTime.now());

                Referral saved = referralRepository.save(referral);

                // =====================================================
                // AUDIT LOG
                // =====================================================

                auditLogService.createAuditLog(
                                facilityAccessService.getCurrentUser(),
                                "REFERRAL_REJECTED",
                                "REFERRAL",
                                saved.getId(),
                                "Referral "
                                                + saved.getReferralNumber()
                                                + " rejected. Reason: "
                                                + rejectionReason,
                                null);

                return mapToResponse(saved);
        }

        // =========================================================
        // CANCEL REFERRAL
        // SOURCE SIDE
        // =========================================================

        @Transactional
        public ReferralResponse cancelReferral(
                        Long referralId,
                        ReferralCancelRequest request) {

                Referral referral = getReferralEntity(referralId);

                facilityAccessService.validateFacilityAccess(
                                referral.getSourceFacility().getId());

                if (referral.getStatus() != ReferralStatus.PENDING) {

                        throw new IllegalStateException(
                                        "Only PENDING referrals can be cancelled. "
                                                        + "Current status: "
                                                        + referral.getStatus());
                }

                String cancellationReason = request.getCancellationReason().trim();

                if (cancellationReason.isBlank()) {

                        throw new IllegalArgumentException(
                                        "Cancellation reason is required");
                }

                referral.setStatus(
                                ReferralStatus.CANCELLED);

                referral.setCancellationReason(
                                cancellationReason);

                referral.setCancelledAt(
                                LocalDateTime.now());

                Referral saved = referralRepository.save(referral);

                // =====================================================
                // AUDIT LOG
                // =====================================================

                auditLogService.createAuditLog(
                                facilityAccessService.getCurrentUser(),
                                "REFERRAL_CANCELLED",
                                "REFERRAL",
                                saved.getId(),
                                "Referral "
                                                + saved.getReferralNumber()
                                                + " cancelled. Reason: "
                                                + cancellationReason,
                                null);

                return mapToResponse(saved);
        }

        // =========================================================
        // MARK REFERRAL AS IN TRANSIT
        // SOURCE SIDE
        // =========================================================

        @Transactional
        public ReferralResponse markInTransit(
                        Long referralId) {

                Referral referral = getReferralEntity(referralId);

                facilityAccessService.validateFacilityAccess(
                                referral.getSourceFacility().getId());

                if (referral.getStatus() != ReferralStatus.ACCEPTED) {

                        throw new IllegalStateException(
                                        "Only ACCEPTED referrals can be marked "
                                                        + "as IN_TRANSIT. Current status: "
                                                        + referral.getStatus());
                }

                if (referral.getReceivingDoctor() == null) {

                        throw new IllegalStateException(
                                        "Referral does not have a receiving doctor");
                }

                referral.setStatus(
                                ReferralStatus.IN_TRANSIT);

                referral.setInTransitAt(
                                LocalDateTime.now());

                Referral saved = referralRepository.save(referral);

                // =====================================================
                // AUDIT LOG
                // =====================================================

                auditLogService.createAuditLog(
                                facilityAccessService.getCurrentUser(),
                                "REFERRAL_IN_TRANSIT",
                                "REFERRAL",
                                saved.getId(),
                                "Referral "
                                                + saved.getReferralNumber()
                                                + " marked as IN_TRANSIT",
                                null);

                return mapToResponse(saved);
        }

        // =========================================================
        // MARK PATIENT AS ARRIVED
        // DESTINATION SIDE
        // =========================================================

        @Transactional
        public ReferralResponse markArrived(
                        Long referralId) {

                Referral referral = getReferralEntity(referralId);

                facilityAccessService.validateFacilityAccess(
                                referral.getDestinationFacility().getId());

                if (referral.getStatus() != ReferralStatus.IN_TRANSIT) {

                        throw new IllegalStateException(
                                        "Only IN_TRANSIT referrals can be marked "
                                                        + "as ARRIVED. Current status: "
                                                        + referral.getStatus());
                }

                referral.setStatus(
                                ReferralStatus.ARRIVED);

                referral.setArrivedAt(
                                LocalDateTime.now());

                Referral saved = referralRepository.save(referral);

                // =====================================================
                // AUDIT LOG
                // =====================================================

                auditLogService.createAuditLog(
                                facilityAccessService.getCurrentUser(),
                                "REFERRAL_ARRIVED",
                                "REFERRAL",
                                saved.getId(),
                                "Referral "
                                                + saved.getReferralNumber()
                                                + " marked as ARRIVED at "
                                                + saved.getDestinationFacility()
                                                                .getFacilityName(),
                                null);

                return mapToResponse(saved);
        }

        // =========================================================
        // COMPLETE REFERRAL
        // DESTINATION SIDE
        // =========================================================

        @Transactional
        public ReferralResponse completeReferral(
                        Long referralId) {

                Referral referral = getReferralEntity(referralId);

                facilityAccessService.validateFacilityAccess(
                                referral.getDestinationFacility().getId());

                if (referral.getStatus() != ReferralStatus.ARRIVED) {

                        throw new IllegalStateException(
                                        "Only ARRIVED referrals can be completed. "
                                                        + "Current status: "
                                                        + referral.getStatus());
                }

                referral.setStatus(
                                ReferralStatus.COMPLETED);

                referral.setCompletedAt(
                                LocalDateTime.now());

                Referral saved = referralRepository.save(referral);

                // =====================================================
                // AUDIT LOG
                // =====================================================

                auditLogService.createAuditLog(
                                facilityAccessService.getCurrentUser(),
                                "REFERRAL_COMPLETED",
                                "REFERRAL",
                                saved.getId(),
                                "Referral "
                                                + saved.getReferralNumber()
                                                + " completed at "
                                                + saved.getDestinationFacility()
                                                                .getFacilityName(),
                                null);

                return mapToResponse(saved);
        }

        // =========================================================
        // GET ALL ACCESSIBLE REFERRALS
        // =========================================================

        public List<ReferralResponse> getAllReferrals() {

                User currentUser = facilityAccessService.getCurrentUser();

                Role role = currentUser.getRole();

                // -----------------------------------------------------
                // STATE HEAD -> ALL REFERRALS
                // -----------------------------------------------------

                if (role == Role.STATE_HEAD) {

                        return referralRepository
                                        .findAll()
                                        .stream()
                                        .map(this::mapToResponse)
                                        .toList();
                }

                validateStaffFacility(currentUser);

                Facility staffFacility = currentUser
                                .getStaff()
                                .getFacility();

                // -----------------------------------------------------
                // REGIONAL HEAD -> DISTRICT
                // -----------------------------------------------------

                if (role == Role.REGIONAL_HEAD) {

                        String district = staffFacility.getDistrict();

                        validateDistrict(district);

                        return referralRepository
                                        .findAccessibleReferralsByDistrict(
                                                        district)
                                        .stream()
                                        .map(this::mapToResponse)
                                        .toList();
                }

                // -----------------------------------------------------
                // FACILITY STAFF -> SOURCE, DESTINATION, DOCTOR, OR SAME STATE
                // -----------------------------------------------------

                return referralRepository
                                .findAccessibleReferralsForDoctor(
                                                staffFacility.getId(),
                                                currentUser.getStaff() != null ? currentUser.getStaff().getId() : 0L,
                                                staffFacility.getState() != null ? staffFacility.getState() : "")
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =========================================================
        // GET REFERRAL BY ID
        // =========================================================

        public ReferralResponse getReferralById(
                        Long id) {

                Referral referral = getReferralEntity(id);

                validateReferralReadAccess(
                                referral);

                return mapToResponse(referral);
        }

        // =========================================================
        // GET REFERRAL BY NUMBER
        // =========================================================

        public ReferralResponse getReferralByNumber(
                        String referralNumber) {

                Referral referral = referralRepository
                                .findByReferralNumber(
                                                referralNumber)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Referral not found: "
                                                                + referralNumber));

                validateReferralReadAccess(
                                referral);

                return mapToResponse(referral);
        }

        // =========================================================
        // GET PATIENT REFERRAL HISTORY
        // =========================================================

        public List<ReferralResponse> getPatientReferrals(
                        Long patientId) {

                User currentUser = facilityAccessService.getCurrentUser();

                Role role = currentUser.getRole();

                // -----------------------------------------------------
                // STATE HEAD -> COMPLETE HISTORY
                // -----------------------------------------------------

                if (role == Role.STATE_HEAD) {

                        return referralRepository
                                        .findByPatientIdOrderByReferredAtDesc(
                                                        patientId)
                                        .stream()
                                        .map(this::mapToResponse)
                                        .toList();
                }

                validateStaffFacility(
                                currentUser);

                Facility staffFacility = currentUser
                                .getStaff()
                                .getFacility();

                // -----------------------------------------------------
                // REGIONAL HEAD -> DISTRICT HISTORY
                // -----------------------------------------------------

                if (role == Role.REGIONAL_HEAD) {

                        String district = staffFacility.getDistrict();

                        validateDistrict(district);

                        return referralRepository
                                        .findPatientReferralsByDistrict(
                                                        patientId,
                                                        district)
                                        .stream()
                                        .map(this::mapToResponse)
                                        .toList();
                }

                // -----------------------------------------------------
                // FACILITY STAFF -> SOURCE OR DESTINATION
                // -----------------------------------------------------

                return referralRepository
                                .findPatientReferralsByFacility(
                                                patientId,
                                                staffFacility.getId())
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =========================================================
        // GET PENDING REFERRALS FOR DESTINATION FACILITY
        // =========================================================

        public List<ReferralResponse> getPendingReferralsForFacility(
                        Long facilityId) {

                Facility facility = facilityRepository
                                .findById(facilityId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Facility not found with id: "
                                                                + facilityId));

                // -----------------------------------------------------
                // FACILITY ACCESS
                // -----------------------------------------------------

                facilityAccessService.validateFacilityAccess(
                                facility.getId());

                return referralRepository
                                .findByDestinationFacilityIdAndStatusOrderByReferredAtAsc(
                                                facilityId,
                                                ReferralStatus.PENDING)
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // =========================================================
        // PRIVATE - GET REFERRAL ENTITY
        // =========================================================

        private Referral getReferralEntity(
                        Long referralId) {

                return referralRepository
                                .findById(referralId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Referral not found with id: "
                                                                + referralId));
        }

        // =========================================================
        // PRIVATE - VALIDATE STAFF FACILITY
        // =========================================================

        private void validateStaffFacility(
                        User user) {

                if (user.getStaff() == null
                                || user.getStaff().getFacility() == null) {

                        throw new IllegalStateException(
                                        "Logged-in user is not linked "
                                                        + "to a valid facility");
                }
        }

        // =========================================================
        // PRIVATE - VALIDATE DISTRICT
        // =========================================================

        private void validateDistrict(
                        String district) {

                if (district == null
                                || district.isBlank()) {

                        throw new IllegalStateException(
                                        "Logged-in user is not linked "
                                                        + "to a valid district");
                }
        }

        // =========================================================
        // PRIVATE - REFERRAL READ ACCESS
        // =========================================================

        private void validateReferralReadAccess(
                        Referral referral) {

                User currentUser = facilityAccessService.getCurrentUser();

                Role role = currentUser.getRole();

                // -----------------------------------------------------
                // STATE HEAD CAN READ EVERYTHING
                // -----------------------------------------------------

                if (role == Role.STATE_HEAD) {
                        return;
                }

                validateStaffFacility(
                                currentUser);

                Facility staffFacility = currentUser
                                .getStaff()
                                .getFacility();

                // -----------------------------------------------------
                // REGIONAL HEAD
                // -----------------------------------------------------

                if (role == Role.REGIONAL_HEAD) {

                        String staffDistrict = staffFacility.getDistrict();

                        validateDistrict(
                                        staffDistrict);

                        String sourceDistrict = referral
                                        .getSourceFacility()
                                        .getDistrict();

                        String destinationDistrict = referral
                                        .getDestinationFacility()
                                        .getDistrict();

                        boolean sourceAccessible = sourceDistrict != null
                                        && staffDistrict
                                                        .equalsIgnoreCase(
                                                                        sourceDistrict);

                        boolean destinationAccessible = destinationDistrict != null
                                        && staffDistrict
                                                        .equalsIgnoreCase(
                                                                        destinationDistrict);

                        if (!sourceAccessible
                                        && !destinationAccessible) {

                                throw new IllegalStateException(
                                                "You cannot access referrals "
                                                                + "outside your district");
                        }

                        return;
                }

                // -----------------------------------------------------
                // FACILITY STAFF
                // SOURCE OR DESTINATION
                // -----------------------------------------------------

                Long staffFacilityId = staffFacility.getId();

                Long sourceFacilityId = referral
                                .getSourceFacility()
                                .getId();

                Long destinationFacilityId = referral
                                .getDestinationFacility()
                                .getId();

                if (!staffFacilityId.equals(
                                sourceFacilityId)
                                && !staffFacilityId.equals(
                                                destinationFacilityId)) {

                        String staffState = staffFacility.getState();
                        String sourceState = referral.getSourceFacility() != null ? referral.getSourceFacility().getState() : null;
                        String destState = referral.getDestinationFacility() != null ? referral.getDestinationFacility().getState() : null;
                        if ((staffState != null && staffState.equalsIgnoreCase(sourceState)) ||
                            (staffState != null && staffState.equalsIgnoreCase(destState))) {
                                return;
                        }

                        throw new IllegalStateException(
                                        "You cannot access this referral");
                }
        }

        // =========================================================
        // MAP ENTITY -> RESPONSE
        // =========================================================

        private ReferralResponse mapToResponse(
                        Referral referral) {

                ReferralResponse response = new ReferralResponse();

                response.setId(
                                referral.getId());

                response.setReferralNumber(
                                referral.getReferralNumber());

                response.setVisitId(
                                referral.getVisit().getId());

                response.setVisitNumber(
                                referral.getVisit().getVisitNumber());

                response.setPatientId(
                                referral.getPatient().getId());

                response.setPatientNumber(
                                referral.getPatient()
                                                .getPatientNumber());

                response.setPatientName(
                                referral.getPatient()
                                                .getFullName());

                response.setSourceFacilityId(
                                referral.getSourceFacility().getId());

                response.setSourceFacilityName(
                                referral.getSourceFacility()
                                                .getFacilityName());

                response.setDestinationFacilityId(
                                referral
                                                .getDestinationFacility()
                                                .getId());

                response.setDestinationFacilityName(
                                referral
                                                .getDestinationFacility()
                                                .getFacilityName());

                if (referral.getReferringDoctor() != null) {
                        response.setReferringDoctorId(
                                        referral
                                                        .getReferringDoctor()
                                                        .getId());

                        response.setReferringDoctorName(
                                        referral
                                                        .getReferringDoctor()
                                                        .getFullName());
                }

                if (referral.getReceivingDoctor() != null) {

                        response.setReceivingDoctorId(
                                        referral
                                                        .getReceivingDoctor()
                                                        .getId());

                        response.setReceivingDoctorName(
                                        referral
                                                        .getReceivingDoctor()
                                                        .getFullName());
                }

                response.setReferralReason(
                                referral.getReferralReason());

                response.setClinicalSummary(
                                referral.getClinicalSummary());

                response.setRiskLevel(
                                referral.getRiskLevel());

                response.setStatus(
                                referral.getStatus());

                response.setReferredAt(
                                referral.getReferredAt());

                response.setAcceptedAt(
                                referral.getAcceptedAt());

                response.setInTransitAt(
                                referral.getInTransitAt());

                response.setArrivedAt(
                                referral.getArrivedAt());

                response.setCompletedAt(
                                referral.getCompletedAt());

                response.setRejectionReason(
                                referral.getRejectionReason());

                response.setRejectedAt(
                                referral.getRejectedAt());

                response.setCancellationReason(
                                referral.getCancellationReason());

                response.setCancelledAt(
                                referral.getCancelledAt());

                return response;
        }
}