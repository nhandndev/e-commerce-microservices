package com.example.shopcore.order.repository;

import java.util.Optional;
import java.util.UUID;

import com.example.shopcore.order.entity.CheckoutKey;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CheckoutKeyRepository extends JpaRepository<CheckoutKey, UUID> {
    // Find an earlier checkout using the key within this user's account.
    Optional<CheckoutKey> findByUserIdAndIdempotencyKey(UUID userId, String idempotencyKey);
}
