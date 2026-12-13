package com.example.shopcore.inventory.repository;

import java.util.UUID;

import com.example.shopcore.inventory.entity.StockAdjustment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockAdjustmentRepository extends JpaRepository<StockAdjustment, UUID> {
    Page<StockAdjustment> findByProductId(UUID productId, Pageable pageable);
}
