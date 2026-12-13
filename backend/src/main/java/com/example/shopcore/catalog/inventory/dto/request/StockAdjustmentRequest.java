package com.example.shopcore.catalog.inventory.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StockAdjustmentRequest {
    @NotNull
    private Integer delta;

    @NotBlank
    @Size(max = 200)
    private String reason;
}
