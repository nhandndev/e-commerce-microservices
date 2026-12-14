package com.example.shopcore.cart.repository;

import java.util.List;
import java.util.UUID;

import com.example.shopcore.cart.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {
    List<CartItem> findAllByCart_IdOrderByCreatedAtAscIdAsc(UUID cartId);
}
