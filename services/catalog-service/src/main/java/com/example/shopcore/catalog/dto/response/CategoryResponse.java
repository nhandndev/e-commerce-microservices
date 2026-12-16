package com.example.shopcore.catalog.dto.response;

import java.util.UUID;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CategoryResponse {
    private final UUID id;
    private final String name;
    private final boolean active;
}
