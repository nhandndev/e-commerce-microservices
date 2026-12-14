package com.example.shopcore.order.entity;

import java.util.UUID;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "order_items")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, updatable = false)
    private Order order;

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
}
