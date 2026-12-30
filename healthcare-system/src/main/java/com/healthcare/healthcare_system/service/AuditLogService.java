package com.healthcare.healthcare_system.service;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.healthcare.healthcare_system.entity.AuditLog;
import com.healthcare.healthcare_system.entity.User;
import com.healthcare.healthcare_system.exception.ResourceNotFoundException;
import com.healthcare.healthcare_system.repository.AuditLogRepository;
import com.healthcare.healthcare_system.repository.UserRepository;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public AuditLogService(
            AuditLogRepository auditLogRepository,
            UserRepository userRepository) {

        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
    }

    // =========================================================
    // CREATE AUDIT LOG
    // =========================================================

    @Transactional
    public AuditLog createAuditLog(
            User user,
            String action,
            String entityType,
            Long entityId,
            String description,
            String ipAddress) {

        AuditLog auditLog = new AuditLog();

        auditLog.setUser(user);
        auditLog.setAction(action);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setDescription(description);
        auditLog.setIpAddress(ipAddress);

        return auditLogRepository.save(auditLog);
    }

    // =========================================================
    // GET CURRENT USER
    // =========================================================

    private User getCurrentUser() {

        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Logged-in user not found"));
    }

    // =========================================================
    // GET ALL AUDIT LOGS
    // =========================================================

    @Transactional(readOnly = true)
    public List<AuditLog> getAllAuditLogs() {

        return auditLogRepository
                .findAllByOrderByCreatedAtDesc();
    }

    // =========================================================
    // GET CURRENT USER'S AUDIT LOGS
    // =========================================================

    @Transactional(readOnly = true)
    public List<AuditLog> getMyAuditLogs() {

        User currentUser = getCurrentUser();

        return auditLogRepository
                .findByUserIdOrderByCreatedAtDesc(
                        currentUser.getId());
    }

    // =========================================================
    // GET ENTITY HISTORY
    // =========================================================

    @Transactional(readOnly = true)
    public List<AuditLog> getEntityHistory(
            String entityType,
            Long entityId) {

        return auditLogRepository
                .findByEntityTypeAndEntityIdOrderByCreatedAtDesc(
                        entityType,
                        entityId);
    }
}