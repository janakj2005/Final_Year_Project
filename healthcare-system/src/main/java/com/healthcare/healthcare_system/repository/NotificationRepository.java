package com.healthcare.healthcare_system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthcare.healthcare_system.entity.Notification;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByUser_IdOrderByCreatedAtDesc(
            Long userId);

    List<Notification> findByUser_IdAndReadFalseOrderByCreatedAtDesc(
            Long userId);

    long countByUser_IdAndReadFalse(
            Long userId);
}