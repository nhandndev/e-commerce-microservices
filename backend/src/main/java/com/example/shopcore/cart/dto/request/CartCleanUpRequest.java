package com.example.shopcore.cart.dto.request;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Builder
@Getter
@Setter
public class CartCleanUpRequest {
    private UUID orderId;
}
