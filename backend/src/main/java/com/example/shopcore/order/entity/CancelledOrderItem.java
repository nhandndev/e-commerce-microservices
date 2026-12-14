package com.example.shopcore.order.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "cancelled_order_items")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CancelledOrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "source_order_id", nullable = false, updatable = false)
    private UUID sourceOrderId;

    @Column(name = "product_id", nullable = false, updatable = false)
    private UUID productId;

    @Column(name = "sku_snapshot", nullable = false, length = 64, updatable = false)
    private String skuSnapshot;

    @Column(name = "name_snapshot", nullable = false, length = 200, updatable = false)
    private String nameSnapshot;

    @Column(name = "unit_price_vnd", nullable = false, updatable = false)
    private long unitPriceSnapshotVnd;

    @Column(nullable = false, updatable = false)
    private int quantity;

    @CreationTimestamp
    @Column(name = "cancelled_at", nullable = false, updatable = false)
    private Instant cancelledAt;
}
