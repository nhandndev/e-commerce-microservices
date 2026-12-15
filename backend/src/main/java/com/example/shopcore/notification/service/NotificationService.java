package com.example.shopcore.notification.service;

import java.util.UUID;

import com.example.shopcore.notification.entity.Notification;
import com.example.shopcore.notification.enums.NotificationType;
import com.example.shopcore.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public void saveOrderNotification(UUID userId, UUID orderId, NotificationType type) {
        Notification notification = Notification.builder()
                .userId(userId)
                .orderId(orderId)
                .type(type)
                .message(type.getMessage())
                .build();
        notificationRepository.save(notification);
    }
}
