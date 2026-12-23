package com.example.shopcore.order.dto.event;

import com.example.shopcore.order.enums.OutboxEventType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class OrderEventMessage {
    @NotNull
    private UUID eventId;
    @NotNull
    private UUID orderId;
    @NotNull
    private UUID userId;
    @NotNull
    private OutboxEventType eventType;
    private Instant occurredAt;
}