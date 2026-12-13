package com.example.shopcore.inventory.dto.response;

import java.time.Instant;
import java.util.UUID;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StockAdjustmentResponse {
    private final UUID id;
    private final UUID productId;
    private final int delta;
    private final String reason;
    private final UUID actorId;
    private final Instant createdAt;
}
