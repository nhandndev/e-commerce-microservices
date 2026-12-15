package com.example.shopcore.cart.repository;

import java.util.Optional;
import java.util.UUID;

import com.example.shopcore.cart.model.Cart;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface CartRepository extends JpaRepository<Cart, UUID> {
    Optional<Cart> findByUserId(UUID userId);

    // Let only one checkout prepare an order from this cart at a time.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Cart> findCartWithWriteLockByUserId(UUID userId);
}
