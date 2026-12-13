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
        // Check Origin when the client sends it. Tools like curl may omit it.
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
        // The browser can send the cookie automatically, so require a matching Origin
        // before passing the refresh token to the service.
        if (refreshToken != null) {
            requireTrustedOrigin(request.getHeader(HttpHeaders.ORIGIN));
        }
        return tokenResponse(authService.refresh(refreshToken), "Token refreshed.", request);
    }

    private void requireTrustedOrigin(String origin) {
        // An origin must match the configured scheme, host, and port.
        if (!trustedOrigin.equals(origin)) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
    }

    private ResponseEntity<ApiResponse<AuthenticationResponse>> tokenResponse(
            AuthenticationResponse tokens, String message, HttpServletRequest request) {
        // Set the initial refresh cookie on login and replace it on each successful refresh.
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE, tokens.getRefreshToken())
                .httpOnly(true) // Keep the refresh token out of JavaScript.
                .secure(request.isSecure()) // Require HTTPS for the cookie when this request uses HTTPS.
                .sameSite("Lax") // Keep the cookie off cross-site POST requests.
                .path("/api/v1/auth") // Scope the cookie to auth routes.
                .maxAge(JwtService.REFRESH_TTL) // Match the refresh token lifetime.
                .build();

        // Return the access token in JSON and the refresh token in Set-Cookie.
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store") // Keep token responses out of caches.
                .body(ApiResponse.<AuthenticationResponse>builder()
                        .success(true)
                        .message(message)
                        .data(tokens)
                        .build());
    }
}
