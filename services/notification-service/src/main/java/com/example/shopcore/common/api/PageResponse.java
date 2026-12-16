package com.example.shopcore.common.api;

import java.util.List;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PageResponse<T> {
    private final int page;
    private final int size;
    private final String sort;
    private final int totalPages;
    private final long totalElements;
    private final List<T> content;
}
