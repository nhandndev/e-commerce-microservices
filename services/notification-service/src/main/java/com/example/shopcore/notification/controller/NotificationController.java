package com.example.shopcore.notification.controller;

import com.example.shopcore.common.api.ApiResponse;
import com.example.shopcore.common.api.PageResponse;
import com.example.shopcore.notification.dto.response.NotificationResponse;
import com.example.shopcore.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> listUserNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        ApiResponse<PageResponse<NotificationResponse>> response =
                ApiResponse.<PageResponse<NotificationResponse>>builder()
                        .success(true)
                        .data(notificationService.listUserNotifications(page, size))
                        .build();
        return ResponseEntity.ok(response);
    }
}
