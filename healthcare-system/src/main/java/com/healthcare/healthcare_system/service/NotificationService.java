package com.healthcare.healthcare_system.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.healthcare.healthcare_system.entity.Notification;
import com.healthcare.healthcare_system.entity.User;
import com.healthcare.healthcare_system.repository.NotificationRepository;

@Service
public class NotificationService {

        private final NotificationRepository notificationRepository;
        private final FacilityAccessService facilityAccessService;

        public NotificationService(
                        NotificationRepository notificationRepository,
                        FacilityAccessService facilityAccessService) {

                this.notificationRepository = notificationRepository;
                this.facilityAccessService = facilityAccessService;
        }

        // =========================================================
        // CREATE NOTIFICATION
        // =========================================================

        @Transactional
        public Notification createNotification(
                        User user,
                        String type,
                        String title,
                        String message,
                        String referenceType,
                        Long referenceId) {

                Notification notification = new Notification();

                notification.setUser(user);
                notification.setType(type);
                notification.setTitle(title);
                notification.setMessage(message);
                notification.setReferenceType(referenceType);
                notification.setReferenceId(referenceId);
                notification.setRead(false);

                return notificationRepository.save(notification);
        }

        // =========================================================
        // GET MY NOTIFICATIONS
        // =========================================================

        @Transactional(readOnly = true)
        public List<Notification> getMyNotifications() {

                User currentUser = facilityAccessService.getCurrentUser();

                return notificationRepository
                                .findByUser_IdOrderByCreatedAtDesc(
                                                currentUser.getId());
        }

        // =========================================================
        // GET MY UNREAD NOTIFICATIONS
        // =========================================================

        @Transactional(readOnly = true)
        public List<Notification> getMyUnreadNotifications() {

                User currentUser = facilityAccessService.getCurrentUser();

                return notificationRepository
                                .findByUser_IdAndReadFalseOrderByCreatedAtDesc(
                                                currentUser.getId());
        }

        // =========================================================
        // COUNT MY UNREAD NOTIFICATIONS
        // =========================================================

        @Transactional(readOnly = true)
        public long getMyUnreadCount() {

                User currentUser = facilityAccessService.getCurrentUser();

                return notificationRepository
                                .countByUser_IdAndReadFalse(
                                                currentUser.getId());
        }

        // =========================================================
        // MARK AS READ
        // =========================================================

        @Transactional
        public Notification markAsRead(Long notificationId) {

                User currentUser = facilityAccessService.getCurrentUser();

                Notification notification = notificationRepository
                                .findById(notificationId)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Notification not found with id: "
                                                                + notificationId));

                if (!notification.getUser()
                                .getId()
                                .equals(currentUser.getId())) {

                        throw new IllegalStateException(
                                        "You cannot modify another user's notification");
                }

                notification.setRead(true);

                return notificationRepository.save(notification);
        }

        // =========================================================
        // MARK ALL AS READ
        // =========================================================

        @Transactional
        public void markAllAsRead() {

                User currentUser = facilityAccessService.getCurrentUser();

                List<Notification> notifications = notificationRepository
                                .findByUser_IdAndReadFalseOrderByCreatedAtDesc(
                                                currentUser.getId());

                notifications.forEach(
                                notification -> notification.setRead(true));

                notificationRepository.saveAll(notifications);
        }
}