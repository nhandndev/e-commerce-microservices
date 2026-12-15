package com.example.shopcore.catalog.event;

import java.util.UUID;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ProductChangedEvent {
    private final UUID productId;
}
