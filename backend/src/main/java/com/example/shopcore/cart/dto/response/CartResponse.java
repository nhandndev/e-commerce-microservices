package com.example.shopcore.cart.dto.response;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CartResponse {
    private final Long version;

    @Builder.Default
    private final List<CartItemResponse> items = List.of();
}
