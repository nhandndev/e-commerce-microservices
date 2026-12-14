package com.example.shopcore.order.repository;

import java.util.Optional;
import java.util.UUID;

import com.example.shopcore.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    // Find an order only if it belongs to this customer.
    Optional<Order> findByIdAndCustomerId(UUID id, UUID customerId);

    // Find the order that contains this order item.
    Order findByOrderItems_Id(UUID id);
}
