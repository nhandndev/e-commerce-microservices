package com.example.shopcore.notification.repository;

import java.util.UUID;

import com.example.shopcore.notification.entity.Notification;
import com.example.shopcore.notification.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    Page<Notification> findAllByUserId(UUID userId, Pageable pageable);
    boolean existsByOrderIdAndType(UUID orderId, NotificationType type);
}
