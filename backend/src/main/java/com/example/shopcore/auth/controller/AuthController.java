package com.example.shopcore.auth.controller;

import com.example.shopcore.auth.dto.request.LoginRequest;
import com.example.shopcore.auth.dto.request.RegisterRequest;
import com.example.shopcore.auth.dto.response.AuthenticationResponse;
import com.example.shopcore.auth.dto.response.UserResponse;
import com.example.shopcore.auth.service.AuthService;
import com.example.shopcore.auth.service.JwtService;
import com.example.shopcore.common.api.ApiResponse;
import com.example.shopcore.common.exception.AppException;
import com.example.shopcore.common.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {
    private static final String REFRESH_COOKIE = "shopcore_refresh";

    private final AuthService authService;

    @Value("${shopcore.auth.origin:http://localhost:8080}")
    private String trustedOrigin;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        ApiResponse<UserResponse> apiResponse = ApiResponse.<UserResponse>builder()
                .success(true)
                .message("Registration successful.")
                .data(authService.register(registerRequest))
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> login(
            @Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        String origin = request.getHeader(HttpHeaders.ORIGIN);
        if (origin != null) {
            requireTrustedOrigin(origin);
        }
        return tokenResponse(authService.login(loginRequest), "Login successful.", request);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletRequest request) {
        if (refreshToken != null) {
            requireTrustedOrigin(request.getHeader(HttpHeaders.ORIGIN));
        }
        return tokenResponse(authService.refresh(refreshToken), "Token refreshed.", request);
    }

    private void requireTrustedOrigin(String origin) {
        if (!trustedOrigin.equals(origin)) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
    }

    private ResponseEntity<ApiResponse<AuthenticationResponse>> tokenResponse(
            AuthenticationResponse tokens, String message, HttpServletRequest request) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE, tokens.getRefreshToken())
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite("Lax")
                .path("/api/v1/auth")
                .maxAge(JwtService.REFRESH_TTL)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(ApiResponse.<AuthenticationResponse>builder()
                        .success(true)
                        .message(message)
                        .data(tokens)
                        .build());
    }
}
