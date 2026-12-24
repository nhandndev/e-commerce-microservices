package com.example.shopcore.catalog.dto.response;

import java.util.UUID;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProductResponse {
    private final UUID id;
    private final String sku;
    private final String name;
    private final String description;
    private final UUID categoryId;
    private final long priceVnd;
    private final int stock;
    private final String imageUrl;
}
