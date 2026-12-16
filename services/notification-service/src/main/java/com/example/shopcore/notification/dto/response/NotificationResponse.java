package com.example.shopcore.notification.dto.response;

import java.time.Instant;
import java.util.UUID;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class NotificationResponse {
    private final UUID id;
    private final UUID orderId;
    private final String type;
    private final String message;
    private final Instant createdAt;
}
