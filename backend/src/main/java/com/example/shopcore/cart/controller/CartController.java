package com.example.shopcore.cart.controller;

import java.util.UUID;

import com.example.shopcore.cart.dto.request.AddCartItemRequest;
import com.example.shopcore.cart.dto.request.UpdateCartItemRequest;
import com.example.shopcore.cart.dto.response.AddCartItemResponse;
import com.example.shopcore.cart.dto.response.CartResponse;
import com.example.shopcore.cart.dto.response.UpdateCartItemResponse;
import com.example.shopcore.cart.service.CartService;
import com.example.shopcore.common.api.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/cart")
public class CartController {
    private final CartService cartService;
    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getMyCart() {
        ApiResponse<CartResponse> response = ApiResponse.<CartResponse>builder()
                .success(true)
                .message("Get Cart Success")
                .data(cartService.getMyCart())
                .build();
        return ResponseEntity.ok(response);
    }
    @PostMapping("/items")
    public ResponseEntity<ApiResponse<AddCartItemResponse>> addCartItem(
            @RequestBody @Valid AddCartItemRequest addCartItemRequest) {
        ApiResponse<AddCartItemResponse> response = ApiResponse.<AddCartItemResponse>builder()
                .success(true)
                .message("Add Cart Success")
                .data(cartService.addCartItem(addCartItemRequest))
                .build();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<ApiResponse<UpdateCartItemResponse>> updateCartItem(
            @PathVariable UUID productId, @Valid @RequestBody UpdateCartItemRequest request) {
        UpdateCartItemResponse result = cartService.updateCartItem(productId, request);
        ApiResponse<UpdateCartItemResponse> response = ApiResponse.<UpdateCartItemResponse>builder()
                .success(true)
                .message("Cart item updated.")
                .data(result)
                .build();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<ApiResponse<CartResponse>> removeCartItem(@PathVariable UUID productId) {
        cartService.removeCartItem(productId);
        CartResponse cart = cartService.getMyCart();

        ApiResponse<CartResponse> response = ApiResponse.<CartResponse>builder()
                .success(true)
                .data(cart)
                .build();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearCart() {
        cartService.clearCart();
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(true)
                .message("Cart cleared.")
                .build();
        return ResponseEntity.ok(response);
    }
}
