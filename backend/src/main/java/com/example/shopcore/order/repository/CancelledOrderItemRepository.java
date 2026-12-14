package com.example.shopcore.order.repository;

import java.util.List;
import java.util.UUID;

import com.example.shopcore.order.entity.CancelledOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CancelledOrderItemRepository extends JpaRepository<CancelledOrderItem, UUID> {
    List<CancelledOrderItem> findAllBySourceOrderId(UUID sourceOrderId);
}
