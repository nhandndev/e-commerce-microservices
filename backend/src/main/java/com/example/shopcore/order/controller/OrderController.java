package com.example.shopcore.order.controller;

import com.example.shopcore.common.api.ApiResponse;
import com.example.shopcore.order.dto.request.CheckoutRequest;
import com.example.shopcore.order.dto.response.CheckoutResponse;
import com.example.shopcore.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    @PostMapping("/api/v1/orders/checkout")
    public ResponseEntity<ApiResponse<CheckoutResponse>> checkout(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody CheckoutRequest checkoutRequest) {
        ApiResponse<CheckoutResponse> apiResponse = ApiResponse.<CheckoutResponse>builder()
                .success(true)
                .message("Checkout successful")
                .data(orderService.checkout(idempotencyKey, checkoutRequest))
                .build();
        return ResponseEntity.ok(apiResponse);
    }
}
