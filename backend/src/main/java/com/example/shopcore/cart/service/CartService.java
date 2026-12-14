package com.example.shopcore.cart.service;


import com.example.shopcore.cart.dto.response.CartItemResponse;
import com.example.shopcore.cart.dto.response.CartResponse;
import com.example.shopcore.cart.model.Cart;
import com.example.shopcore.cart.model.CartItem;
import com.example.shopcore.cart.repository.CartItemRepository;
import com.example.shopcore.cart.repository.CartRepository;
import com.example.shopcore.common.exception.AppException;
import com.example.shopcore.common.exception.ErrorCode;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartService {
    private final CartItemRepository cartItemRepository;
    private final CartRepository cartRepository;
    @Transactional
    public CartResponse getMyCart(){
        UUID userId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
        
        Optional<Cart> result = cartRepository.findByUserId(userId);
        if (result.isEmpty()) {
            return CartResponse.builder().build();
        }
        Cart cart = result.get();

        List<CartItem> cartItems = cartItemRepository.findAllByCart_IdOrderByCreatedAtAscIdAsc(cart.getId());
        return CartResponse.builder()
                .version(cart.getVersion())
                .items(cartItems.stream().map(cartItem -> buildCartItemResponse(cartItem)).toList())
                .build();

    }
    public CartItemResponse buildCartItemResponse(CartItem cartItem){
        return CartItemResponse.builder()
                .id(cartItem.getId())
                .quantity(cartItem.getQuantity())
                .productId(cartItem.getProductId())
                .build();
    }
}
