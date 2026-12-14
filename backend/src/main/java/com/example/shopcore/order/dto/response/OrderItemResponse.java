package com.example.shopcore.order.dto.response;

import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class OrderItemResponse {
    private final UUID productId;
    private final String skuSnapshot;
    private final String nameSnapshot;
    private final long unitPriceSnapshotVnd;
    private final int quantity;
}
