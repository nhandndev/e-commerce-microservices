package com.example.shopcore.cart.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.example.shopcore.cart.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {
    Optional<CartItem> findByCart_IdAndProductId(UUID cartId, UUID productId);

    List<CartItem> findAllByCart_IdOrderByCreatedAtAscIdAsc(UUID cartId);

    // Get only the selected items that belong to this cart.
    List<CartItem> findAllByCart_IdAndIdIn(UUID cartId, List<UUID> cartItemIds);

    List<CartItem> findAllByCart_IdAndProductIdIn(UUID cartId, List<UUID> productIds);

    boolean existsByCart_Id(UUID cartId);

    long deleteAllByCart_Id(UUID cartId);
}
