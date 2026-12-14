package com.example.shopcore.order.repository;

import java.util.Optional;
import java.util.UUID;

import com.example.shopcore.order.entity.CheckoutKey;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CheckoutKeyRepository extends JpaRepository<CheckoutKey, UUID> {
    // Find an earlier checkout using the key within this customer's account.
    Optional<CheckoutKey> findByCustomerIdAndIdemKey(UUID customerId, String idemKey);
}
