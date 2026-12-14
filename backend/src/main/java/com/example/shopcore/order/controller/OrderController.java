package com.example.shopcore.order.controller;

import java.util.UUID;

import com.example.shopcore.common.api.ApiResponse;
import com.example.shopcore.common.api.PageResponse;
import com.example.shopcore.order.dto.request.CheckoutRequest;
import com.example.shopcore.order.dto.response.CheckoutResponse;
import com.example.shopcore.order.dto.response.OrderDetailResponse;
import com.example.shopcore.order.dto.response.OrderSummaryResponse;
import com.example.shopcore.order.enums.OrderStatus;
import com.example.shopcore.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor

public class OrderController {
    private final OrderService orderService;

    @GetMapping("/api/v1/orders")
    public ResponseEntity<ApiResponse<PageResponse<OrderSummaryResponse>>> listCustomerOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ApiResponse<PageResponse<OrderSummaryResponse>> apiResponse = ApiResponse.<PageResponse<OrderSummaryResponse>>builder()
                .success(true)
                .message("Orders retrieved successfully.")
                .data(orderService.listCustomerOrders(status, page, size))
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/api/v1/orders/{id}")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> getCustomerOrder(@PathVariable UUID id) {
        OrderDetailResponse order = orderService.getCustomerOrder(id);
        ApiResponse<OrderDetailResponse> apiResponse = ApiResponse.<OrderDetailResponse>builder()
                .success(true)
                .message("Order retrieved successfully.")
                .data(order)
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/api/v1/orders/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> cancelCustomerOrder(@PathVariable UUID id) {
        OrderDetailResponse order = orderService.cancelCustomerOrder(id);
        ApiResponse<OrderDetailResponse> apiResponse = ApiResponse.<OrderDetailResponse>builder()
                .success(true)
                .message("Order cancelled.")
                .data(order)
                .build();
        return ResponseEntity.ok(apiResponse);
    }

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
