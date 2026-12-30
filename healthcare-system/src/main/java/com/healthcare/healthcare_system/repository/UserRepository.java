package com.healthcare.healthcare_system.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.healthcare.healthcare_system.entity.User;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByUsernameIgnoreCase(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameIgnoreCase(String username);

    List<User> findByStaffId(Long staffId);
}