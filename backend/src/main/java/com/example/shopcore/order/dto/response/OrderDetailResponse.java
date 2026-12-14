package com.example.shopcore.order.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.example.shopcore.order.enums.OrderStatus;
import com.example.shopcore.order.enums.PaymentMethod;
import com.example.shopcore.order.enums.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class OrderDetailResponse {
    private final UUID orderId;
    private final OrderStatus status;
    private final PaymentMethod paymentMethod;
    private final PaymentStatus paymentStatus;
    private final long totalVnd;
    private final Instant createdAt;
    private final String recipientName;
    private final String phone;
    private final String addressLine;
    private final List<OrderItemResponse> items;
}
