package com.healthcare.healthcare_system.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.healthcare.healthcare_system.dto.AuditLogResponse;
import com.healthcare.healthcare_system.entity.AuditLog;
import com.healthcare.healthcare_system.service.AuditLogService;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(
            AuditLogService auditLogService) {

        this.auditLogService = auditLogService;
    }

    // =========================================================
    // GET ALL AUDIT LOGS
    // =========================================================

    @GetMapping
    public ResponseEntity<List<AuditLogResponse>>
            getAllAuditLogs() {

        return ResponseEntity.ok(
                auditLogService
                        .getAllAuditLogs()
                        .stream()
                        .map(this::mapToResponse)
                        .toList());
    }

    // =========================================================
    // GET MY AUDIT LOGS
    // =========================================================

    @GetMapping("/my")
    public ResponseEntity<List<AuditLogResponse>>
            getMyAuditLogs() {

        return ResponseEntity.ok(
                auditLogService
                        .getMyAuditLogs()
                        .stream()
                        .map(this::mapToResponse)
                        .toList());
    }

    // =========================================================
    // GET ENTITY HISTORY
    // =========================================================

    @GetMapping("/{entityType}/{entityId}")
    public ResponseEntity<List<AuditLogResponse>>
            getEntityHistory(
                    @PathVariable String entityType,
                    @PathVariable Long entityId) {

        return ResponseEntity.ok(
                auditLogService
                        .getEntityHistory(
                                entityType,
                                entityId)
                        .stream()
                        .map(this::mapToResponse)
                        .toList());
    }

    // =========================================================
    // ENTITY → RESPONSE
    // =========================================================

    private AuditLogResponse mapToResponse(
            AuditLog auditLog) {

        Long userId = null;
        String username = null;

        if (auditLog.getUser() != null) {

            userId = auditLog.getUser().getId();
            username = auditLog.getUser().getUsername();
        }

        return new AuditLogResponse(
                auditLog.getId(),
                userId,
                username,
                auditLog.getAction(),
                auditLog.getEntityType(),
                auditLog.getEntityId(),
                auditLog.getDescription(),
                auditLog.getCreatedAt(),
                auditLog.getIpAddress());
    }
}