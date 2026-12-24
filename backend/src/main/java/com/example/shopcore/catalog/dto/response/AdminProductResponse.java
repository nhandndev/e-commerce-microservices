package com.example.shopcore.catalog.dto.response;

import java.util.UUID;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminProductResponse {
    private final UUID id;
    private final String sku;
    private final String name;
    private final String description;
    private final UUID categoryId;
    private final long priceVnd;
    private final int stock;
    private final boolean active;
    private final Long version;
    private final String imageUrl;
}
