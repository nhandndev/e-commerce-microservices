package com.example.shopcore.auth.controller;

import com.example.shopcore.auth.dto.request.ServiceTokenRequest;
import com.example.shopcore.auth.dto.response.ServiceTokenResponse;
import com.example.shopcore.auth.service.AuthService;
import com.example.shopcore.common.api.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/oauth2")
public class ServiceTokenController {
    private final AuthService authService;

    @PostMapping("/token")
    public ResponseEntity<ApiResponse<ServiceTokenResponse>> createServiceToken(
            @Valid @RequestBody ServiceTokenRequest request) {
        ApiResponse<ServiceTokenResponse> response = ApiResponse.<ServiceTokenResponse>builder()
                .success(true)
                .message("Service token created.")
                .data(authService.createServiceToken(request))
                .build();
        return ResponseEntity.ok(response);
    }
}
