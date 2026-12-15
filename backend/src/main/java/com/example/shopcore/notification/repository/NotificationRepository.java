package com.example.shopcore.notification.repository;

import java.util.UUID;

import com.example.shopcore.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
}
