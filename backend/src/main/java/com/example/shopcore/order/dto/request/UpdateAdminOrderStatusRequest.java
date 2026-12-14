package com.example.shopcore.order.dto.request;

import com.example.shopcore.order.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateAdminOrderStatusRequest {
    @NotNull
    private OrderStatus status;
}
