package com.example.shopcore.cart.controller;

import com.example.shopcore.cart.dto.response.CartResponse;
import com.example.shopcore.cart.service.CartService;
import com.example.shopcore.common.api.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/cart")
public class CartController {
    private final CartService cartService;
    @GetMapping
    public ApiResponse<CartResponse> getMyCart() {
        return ApiResponse.<CartResponse>builder()
                .success(true)
                .message("Get Cart Success")
                .data(cartService.getMyCart())
                .build();
    }
}
