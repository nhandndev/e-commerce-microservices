package com.example.shopcore.cart.service;


import com.example.shopcore.cart.dto.request.AddCartItemRequest;
import com.example.shopcore.cart.dto.request.UpdateCartItemRequest;
import com.example.shopcore.cart.dto.response.AddCartItemResponse;
import com.example.shopcore.cart.dto.response.CartItemResponse;
import com.example.shopcore.cart.dto.response.CartResponse;
import com.example.shopcore.cart.dto.response.UpdateCartItemResponse;
import com.example.shopcore.cart.model.Cart;
import com.example.shopcore.cart.model.CartItem;
import com.example.shopcore.cart.repository.CartItemRepository;
import com.example.shopcore.cart.repository.CartRepository;
import com.example.shopcore.catalog.entity.Product;
import com.example.shopcore.catalog.repository.ProductRepository;
import com.example.shopcore.common.exception.AppException;
import com.example.shopcore.common.exception.ErrorCode;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartService {
    private final CartItemRepository cartItemRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    @Transactional
    public CartResponse getCurrentUserCart(){
        UUID userId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());

        Optional<Cart> existingCart = cartRepository.findByUserId(userId);
        if (existingCart.isEmpty()) {
            return CartResponse.builder().build();
        }
        Cart cart = existingCart.get();

        List<CartItem> cartItems = cartItemRepository.findAllByCart_IdOrderByCreatedAtAscIdAsc(cart.getId());
        return CartResponse.builder()
                .version(cart.getVersion())
                .items(cartItems.stream().map(cartItem -> buildCartItemResponse(cartItem)).toList())
             .build();

    }

    @Transactional
    public AddCartItemResponse addCartItem(AddCartItemRequest addCartItemRequest) {
        Product product = productRepository.findByIdAndActiveTrue(addCartItemRequest.getProductId())
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        UUID userId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
        Optional<Cart> existingCart = cartRepository.findByUserId(userId);
        Cart cart;
        if (existingCart.isPresent()) {
            cart = existingCart.get();
            cart.setUpdatedAt(Instant.now());
            cartRepository.save(cart);
        } else {
            cart = Cart.builder()
                    .userId(userId)
                    .build();
            cart = cartRepository.save(cart);
        }
        Optional<CartItem> existingCartItem = cartItemRepository
                .findByCart_IdAndProductId(cart.getId(), product.getId());

        CartItem cartItem;
        if (existingCartItem.isPresent()) {
            cartItem = existingCartItem.get();
        } else {
            cartItem = CartItem.builder()
                    .cart(cart)
                    .productId(product.getId())
                    .quantity(0)
                    .build();
        }

        int newQuantity = cartItem.getQuantity() + addCartItemRequest.getQuantity();
        if (newQuantity > 99) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }

        cartItem.setQuantity(newQuantity);
        CartItem savedItem = cartItemRepository.save(cartItem);

        return AddCartItemResponse.builder()
                .id(savedItem.getId())
                .productId(product.getId())
                .quantity(newQuantity)
                .build();
    }

    @Transactional
    public UpdateCartItemResponse updateCartItem(UUID productId, UpdateCartItemRequest updateCartItemRequest) {
        Product product = productRepository.findByIdAndActiveTrue(productId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        UUID userId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));
        CartItem cartItem = cartItemRepository.findByCart_IdAndProductId(cart.getId(), product.getId())
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));

        int quantity = updateCartItemRequest.getQuantity();
        if (cartItem.getQuantity() != quantity) {
            cart.setUpdatedAt(Instant.now());
            cartRepository.save(cart);
            cartItem.setQuantity(quantity);
            cartItem = cartItemRepository.save(cartItem);
        }
        return UpdateCartItemResponse.builder()
                .id(cartItem.getId())
                .productId(product.getId())
                .quantity(cartItem.getQuantity())
                .build();
    }
    @Transactional
    public void removeCartItem(UUID productId) {
        UUID userId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));
        CartItem cartItem = cartItemRepository.findByCart_IdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));

        cartItemRepository.delete(cartItem);
        cart.setUpdatedAt(Instant.now());
        cartRepository.save(cart);
    }

    @Transactional
    public void clearCart() {
        UUID userId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
        Optional<Cart> existingCart = cartRepository.findByUserId(userId);
        if (existingCart.isEmpty()) {
            return;
        }

        Cart cart = existingCart.get();
        long deletedItems = cartItemRepository.deleteAllByCart_Id(cart.getId());
        if (deletedItems > 0) {
            cart.setUpdatedAt(Instant.now());
            cartRepository.save(cart);
        }
    }

    public CartItemResponse buildCartItemResponse(CartItem cartItem){
        return CartItemResponse.builder()
                .id(cartItem.getId())
                .quantity(cartItem.getQuantity())
                .productId(cartItem.getProductId())
                .build();
    }
}
