package com.example.shopcore.notification.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateNotificationRequest {
    @NotNull
    private UUID userId;

    @NotNull
    private UUID orderId;

    @NotBlank
    private String type;
}
