package com.example.shopcore.cart.dto.response;

import java.util.UUID;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AddCartItemResponse {
    private final UUID id;
    private final UUID productId;
    private final int quantity;
}
