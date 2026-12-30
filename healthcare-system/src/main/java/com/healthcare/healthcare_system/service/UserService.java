package com.healthcare.healthcare_system.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.healthcare.healthcare_system.dto.UserRequest;
import com.healthcare.healthcare_system.entity.Staff;
import com.healthcare.healthcare_system.entity.User;
import com.healthcare.healthcare_system.exception.DuplicateResourceException;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.StaffRepository;
import com.healthcare.healthcare_system.repository.UserRepository;

@Service
public class UserService {

        private final UserRepository userRepository;
        private final StaffRepository staffRepository;
        private final PasswordEncoder passwordEncoder;

        public UserService(
                        UserRepository userRepository,
                        StaffRepository staffRepository,
                        PasswordEncoder passwordEncoder) {

                this.userRepository = userRepository;
                this.staffRepository = staffRepository;
                this.passwordEncoder = passwordEncoder;
        }

        public User createUser(UserRequest request) {

                // Check duplicate username
                if (userRepository.existsByUsername(request.getUsername())) {
                        throw new DuplicateResourceException(
                                        "Username already exists: " + request.getUsername());
                }

                // Find staff
                Staff staff = staffRepository
                                .findById(request.getStaffId())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Staff not found with id: "
                                                                + request.getStaffId()));

                // Check whether staff already has a user account
                if (!userRepository
                                .findByStaffId(request.getStaffId())
                                .isEmpty()) {

                        throw new DuplicateResourceException(
                                        "User account already exists for staff id: "
                                                        + request.getStaffId());
                }

                User user = new User();

                user.setUsername(request.getUsername());

                user.setPassword(
                                passwordEncoder.encode(request.getPassword()));

                user.setRole(request.getRole());
                user.setEnabled(true);
                user.setStaff(staff);

                return userRepository.save(user);
        }
}