package com.example.shopcore.cart.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.example.shopcore.cart.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {
    Optional<CartItem> findByCart_IdAndProductId(UUID cartId, UUID productId);

    List<CartItem> findAllByCart_IdOrderByCreatedAtAscIdAsc(UUID cartId);

    long deleteAllByCart_Id(UUID cartId);
}
