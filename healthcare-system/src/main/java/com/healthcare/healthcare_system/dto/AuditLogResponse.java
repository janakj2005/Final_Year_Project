package com.healthcare.healthcare_system.dto;

import java.time.LocalDateTime;

public class AuditLogResponse {

    private Long id;

    private Long userId;
    private String username;

    private String action;

    private String entityType;
    private Long entityId;

    private String description;

    private LocalDateTime createdAt;

    private String ipAddress;

    public AuditLogResponse(
            Long id,
            Long userId,
            String username,
            String action,
            String entityType,
            Long entityId,
            String description,
            LocalDateTime createdAt,
            String ipAddress) {

        this.id = id;
        this.userId = userId;
        this.username = username;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.description = description;
        this.createdAt = createdAt;
        this.ipAddress = ipAddress;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getAction() {
        return action;
    }

    public String getEntityType() {
        return entityType;
    }

    public Long getEntityId() {
        return entityId;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getIpAddress() {
        return ipAddress;
    }
}