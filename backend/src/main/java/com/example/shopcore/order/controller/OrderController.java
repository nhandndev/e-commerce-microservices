package com.example.shopcore.order.controller;

import java.util.UUID;

import com.example.shopcore.common.api.ApiResponse;
import com.example.shopcore.common.api.PageResponse;
import com.example.shopcore.order.dto.request.CheckoutRequest;
import com.example.shopcore.order.dto.request.UpdateAdminOrderStatusRequest;
import com.example.shopcore.order.dto.response.CheckoutResponse;
import com.example.shopcore.order.dto.response.OrderDetailResponse;
import com.example.shopcore.order.dto.response.OrderSummaryResponse;
import com.example.shopcore.order.enums.OrderStatus;
import com.example.shopcore.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class OrderController {
    private final OrderService orderService;

    @GetMapping("/admin/orders")
    public ResponseEntity<ApiResponse<PageResponse<OrderSummaryResponse>>> listAdminOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ApiResponse<PageResponse<OrderSummaryResponse>> response = ApiResponse.<PageResponse<OrderSummaryResponse>>builder()
                .success(true)
                .message("Orders retrieved successfully.")
                .data(orderService.listAdminOrders(status, page, size))
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/orders/{id}")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> getAdminOrderDetail(@PathVariable("id") UUID orderId) {
        ApiResponse<OrderDetailResponse> response = ApiResponse.<OrderDetailResponse>builder()
                .success(true)
                .message("Order retrieved successfully.")
                .data(orderService.getAdminOrderDetail(orderId))
                .build();
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/admin/orders/{id}/status")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> updateAdminOrderStatus(
            @PathVariable("id") UUID orderId, @Valid @RequestBody UpdateAdminOrderStatusRequest request) {
        ApiResponse<OrderDetailResponse> response = ApiResponse.<OrderDetailResponse>builder()
                .success(true)
                .message("Order status updated.")
                .data(orderService.updateAdminOrderStatus(orderId, request.getStatus()))
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<PageResponse<OrderSummaryResponse>>> listUserOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ApiResponse<PageResponse<OrderSummaryResponse>> apiResponse = ApiResponse.<PageResponse<OrderSummaryResponse>>builder()
                .success(true)
                .message("Orders retrieved successfully.")
                .data(orderService.listUserOrders(status, page, size))
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> getUserOrderDetail(@PathVariable("id") UUID orderId) {
        ApiResponse<OrderDetailResponse> apiResponse = ApiResponse.<OrderDetailResponse>builder()
                .success(true)
                .message("Order retrieved successfully.")
                .data(orderService.getUserOrderDetail(orderId))
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/orders/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> cancelUserOrder(@PathVariable("id") UUID orderId) {
        ApiResponse<OrderDetailResponse> apiResponse = ApiResponse.<OrderDetailResponse>builder()
                .success(true)
                .message("Order cancelled.")
                .data(orderService.cancelUserOrder(orderId))
                .build();
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/orders/checkout")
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
