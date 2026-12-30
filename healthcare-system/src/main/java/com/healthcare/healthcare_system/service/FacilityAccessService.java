package com.healthcare.healthcare_system.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.healthcare.healthcare_system.entity.Facility;
import com.healthcare.healthcare_system.entity.Role;
import com.healthcare.healthcare_system.entity.User;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.FacilityRepository;
import com.healthcare.healthcare_system.repository.UserRepository;

@Service
public class FacilityAccessService {

        private final UserRepository userRepository;
        private final FacilityRepository facilityRepository;

        public FacilityAccessService(
                        UserRepository userRepository,
                        FacilityRepository facilityRepository) {

                this.userRepository = userRepository;
                this.facilityRepository = facilityRepository;
        }

        // =========================================================
        // VALIDATE FACILITY ACCESS
        // =========================================================

        public void validateFacilityAccess(Long facilityId) {

                String username = SecurityContextHolder
                                .getContext()
                                .getAuthentication()
                                .getName();

                User currentUser = userRepository
                                .findByUsername(username)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Logged-in user not found"));

                Role role = currentUser.getRole();

                // STATE HEAD → ALL FACILITIES
                // =========================================================
                // STATE HEAD → SAME STATE ONLY
                // =========================================================

                if (role == Role.STATE_HEAD) {

                        if (currentUser.getStaff() == null
                                        || currentUser.getStaff().getFacility() == null) {

                                throw new IllegalStateException(
                                                "State head is not linked "
                                                                + "to a valid facility");
                        }

                        Facility requestedFacility = facilityRepository
                                        .findById(facilityId)
                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                        "Facility not found with id: "
                                                                        + facilityId));

                        String staffState = currentUser
                                        .getStaff()
                                        .getFacility()
                                        .getState();

                        String requestedState = requestedFacility.getState();

                        if (staffState == null
                                        || requestedState == null
                                        || !staffState.equalsIgnoreCase(
                                                        requestedState)) {

                                throw new IllegalStateException(
                                                "You cannot access resources "
                                                                + "outside your state");
                        }

                        return;
                }

                if (currentUser.getStaff() == null
                                || currentUser.getStaff().getFacility() == null) {

                        throw new IllegalStateException(
                                        "Logged-in user is not linked "
                                                        + "to a valid facility");
                }

                Facility staffFacility = currentUser.getStaff().getFacility();

                // REGIONAL HEAD → SAME DISTRICT
                if (role == Role.REGIONAL_HEAD) {

                        Facility requestedFacility = facilityRepository
                                        .findById(facilityId)
                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                        "Facility not found with id: "
                                                                        + facilityId));

                        String staffDistrict = staffFacility.getDistrict();

                        String requestedDistrict = requestedFacility.getDistrict();

                        if (staffDistrict == null
                                        || requestedDistrict == null
                                        || !staffDistrict.equalsIgnoreCase(
                                                        requestedDistrict)) {

                                throw new IllegalStateException(
                                                "You cannot access resources "
                                                                + "outside your district");
                        }

                        return;
                }

                // FACILITY-LEVEL STAFF → OWN FACILITY OR SAME STATE
                if (!staffFacility.getId().equals(facilityId)) {
                        Facility requestedFacility = facilityRepository.findById(facilityId).orElse(null);
                        if (requestedFacility != null) {
                                String staffState = staffFacility.getState();
                                String requestedState = requestedFacility.getState();
                                if (staffState != null && requestedState != null && staffState.equalsIgnoreCase(requestedState)) {
                                        return; // Allowed within same health network state
                                }
                        }

                        throw new IllegalStateException(
                                        "You cannot access resources "
                                                        + "belonging to another facility");
                }
        }

        public User getCurrentUser() {

                String username = SecurityContextHolder
                                .getContext()
                                .getAuthentication()
                                .getName();

                return userRepository
                                .findByUsername(username)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Logged-in user not found"));
        }
}