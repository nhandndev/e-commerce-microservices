package com.example.shopcore.order.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "checkout_keys")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
public class CheckoutKey {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private UUID userId;

    @Column(name = "idem_key", nullable = false, length = 128)
    private String idempotencyKey;

    @Column(name = "intent_hash", nullable = false)
    private byte[] intentHash;

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
