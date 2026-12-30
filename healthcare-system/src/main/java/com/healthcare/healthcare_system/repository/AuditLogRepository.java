package com.healthcare.healthcare_system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthcare.healthcare_system.entity.AuditLog;

public interface AuditLogRepository
        extends JpaRepository<AuditLog, Long> {

    // All audit logs, newest first
    List<AuditLog> findAllByOrderByCreatedAtDesc();

    // Logs performed by a particular user
    List<AuditLog> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Logs for a particular entity
    List<AuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(
            String entityType,
            Long entityId);
}