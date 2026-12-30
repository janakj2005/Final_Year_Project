package com.healthcare.healthcare_system.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.healthcare.healthcare_system.dto.NotificationResponse;
import com.healthcare.healthcare_system.entity.Notification;
import com.healthcare.healthcare_system.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    // =========================================================
    // GET MY NOTIFICATIONS
    // =========================================================

    @GetMapping
    public ResponseEntity<List<NotificationResponse>>
            getMyNotifications() {

        return ResponseEntity.ok(
                notificationService
                        .getMyNotifications()
                        .stream()
                        .map(this::mapToResponse)
                        .toList());
    }

    // =========================================================
    // GET MY UNREAD NOTIFICATIONS
    // =========================================================

    @GetMapping("/unread")
    public ResponseEntity<List<NotificationResponse>>
            getMyUnreadNotifications() {

        return ResponseEntity.ok(
                notificationService
                        .getMyUnreadNotifications()
                        .stream()
                        .map(this::mapToResponse)
                        .toList());
    }

    // =========================================================
    // GET UNREAD COUNT
    // =========================================================

    @GetMapping("/unread/count")
    public ResponseEntity<Long> getMyUnreadCount() {

        return ResponseEntity.ok(
                notificationService
                        .getMyUnreadCount());
    }

    // =========================================================
    // MARK ONE AS READ
    // =========================================================

    @PatchMapping("/{id}/read")
    public ResponseEntity<NotificationResponse>
            markAsRead(
                    @PathVariable Long id) {

        return ResponseEntity.ok(
                mapToResponse(
                        notificationService
                                .markAsRead(id)));
    }

    // =========================================================
    // MARK ALL AS READ
    // =========================================================

    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead() {

        notificationService.markAllAsRead();

        return ResponseEntity.noContent().build();
    }

    // =========================================================
    // ENTITY → RESPONSE
    // =========================================================

    private NotificationResponse mapToResponse(
            Notification notification) {

        return new NotificationResponse(
                notification.getId(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getReferenceType(),
                notification.getReferenceId(),
                notification.isRead(),
                notification.getCreatedAt());
    }
}