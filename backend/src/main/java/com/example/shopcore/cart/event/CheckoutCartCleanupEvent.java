package com.example.shopcore.cart.event;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Builder
@Getter
@Setter
public class CheckoutCartCleanupEvent {
    private UUID orderId;
}
