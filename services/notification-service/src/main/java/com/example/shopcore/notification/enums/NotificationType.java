package com.example.shopcore.notification.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum NotificationType {
    ORDER_CREATED("Your order was placed successfully."),
    ORDER_CANCELLED("Your order was cancelled.");

    private final String message;
}
