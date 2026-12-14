package com.example.shopcore.cart.repository;

import java.util.Optional;
import java.util.UUID;

import com.example.shopcore.cart.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, UUID> {
    Optional<Cart> findByUserId(UUID userId);
}
