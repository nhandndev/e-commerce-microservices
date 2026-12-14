package com.example.shopcore.cart.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddCartItemRequest {
    @NotNull
    private UUID productId;

    @NotNull
    @Min(1)
    @Max(99)
    private Integer quantity;


}
