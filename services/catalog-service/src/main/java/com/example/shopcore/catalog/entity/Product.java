package com.example.shopcore.catalog.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "products")
@Getter
@NoArgsConstructor
public class Product {
    public Product(String sku) {
        this.sku = sku;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Setter
    @Column(name = "category_id", nullable = false)
    private UUID categoryId;

    @Column(nullable = false, length = 64, updatable = false)
    private String sku;

    @Setter
    @Column(nullable = false, length = 200)
    private String name;

    @Setter
    @Column(length = 2000)
    private String description;

    @Setter
    @Column(name = "price_vnd", nullable = false)
    private long priceVnd;

    @Setter
    @Column(nullable = false)
    private int stock;

    @Setter
    @Column(nullable = false)
    private boolean active = true;

    @Version
    @Column(nullable = false)
    private Long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
