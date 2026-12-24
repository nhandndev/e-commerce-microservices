package com.example.shopcore.media.dto.response;

import java.util.UUID;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProductMediaResponse {
    private UUID id;
    private UUID productId;
    private String contentType;
    private Long sizeBytes;
    private Integer sortOrder;
    private Boolean primary;
    private String imageUrl;
}
