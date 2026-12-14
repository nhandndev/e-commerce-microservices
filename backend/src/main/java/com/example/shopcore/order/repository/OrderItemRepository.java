package com.example.shopcore.order.repository;

import java.util.List;
import java.util.UUID;

import com.example.shopcore.order.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {
    List<OrderItem> findAllByOrder_Id(UUID orderId);
}
