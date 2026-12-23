package com.example.shopcore.notification.service;

import java.util.List;
import java.util.UUID;

import com.example.shopcore.common.api.PageResponse;
import com.example.shopcore.common.exception.AppException;
import com.example.shopcore.common.exception.ErrorCode;
import com.example.shopcore.notification.dto.response.NotificationResponse;
import com.example.shopcore.notification.entity.Notification;
import com.example.shopcore.notification.enums.NotificationType;
import com.example.shopcore.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> listUserNotifications(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }
        UUID userId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        PageRequest pageRequest = PageRequest.of(page, size, sort);
        Page<Notification> notifications = notificationRepository.findAllByUserId(userId, pageRequest);
        List<NotificationResponse> notificationResponses = notifications.stream()
                .map(notification -> buildNotificationResponse(notification))
                .toList();
        return PageResponse.<NotificationResponse>builder()
                .page(pageRequest.getPageNumber())
                .size(pageRequest.getPageSize())
                .sort("createdAt,desc")
                .totalElements(notifications.getTotalElements())
                .totalPages(notifications.getTotalPages())
                .content(notificationResponses)
                .build();
    }

    public NotificationResponse buildNotificationResponse(Notification notification){
        return NotificationResponse.builder()
                .id(notification.getId())
                .type(notification.getType())
                .orderId(notification.getOrderId())
                .createdAt(notification.getCreatedAt())
                .message(notification.getMessage())
                .build();
    }
    @Transactional
    public void saveOrderNotification(UUID userId, UUID orderId, NotificationType type) {
        if (notificationRepository.existsByOrderIdAndType(orderId, type)) {
            return;
        }

        Notification notification = Notification.builder()
                .userId(userId)
                .orderId(orderId)
                .type(type)
                .message(type.getMessage())
                .build();
        notificationRepository.save(notification);
    }
}
