package com.example.shopcore.inventory.dto.response;

import java.util.UUID;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdjustStockResponse {
    private final UUID productId;
    private final int stock;
    private final UUID adjustmentId;
}
