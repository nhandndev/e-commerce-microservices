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
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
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

    // Set shopcore.auth.origin to the frontend origin, including its scheme and port.
    @Value("${shopcore.auth.origin:${SHOPCORE_AUTH_ORIGIN:http://127.0.0.1:5173}}")
    private String trustedOrigin;

    @SecurityRequirements
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        ApiResponse<UserResponse> apiResponse = ApiResponse.<UserResponse>builder()
                .success(true)
                .message("Registration successful.")
                .data(authService.register(registerRequest))
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUserProfile() {
        ApiResponse<UserResponse> response = ApiResponse.<UserResponse>builder()
                .success(true)
                .data(authService.getCurrentUserProfile())
                .build();
        return ResponseEntity.ok(response);
    }

    @SecurityRequirements
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> login(
            @Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        // If the request has an Origin, check that we trust it.
        String origin = request.getHeader(HttpHeaders.ORIGIN);
        if (origin != null) {
            requireTrustedOrigin(origin);
        }
        return buildTokenResponseWithRefreshCookie(authService.login(loginRequest), "Login successful.", request);
    }

    @SecurityRequirements
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthenticationResponse>> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletRequest request) {
        // Check Origin because the browser can send the cookie on its own.
        if (refreshToken != null) {
            requireTrustedOrigin(request.getHeader(HttpHeaders.ORIGIN));
        }
        return buildTokenResponseWithRefreshCookie(authService.refresh(refreshToken), "Token refreshed.", request);
    }

    private void requireTrustedOrigin(String origin) {
        // Reject missing or unexpected origins when this check is required.
        if (!trustedOrigin.equals(origin)) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
    }

    private ResponseEntity<ApiResponse<AuthenticationResponse>> buildTokenResponseWithRefreshCookie(
            AuthenticationResponse tokens, String message, HttpServletRequest request) {
        // Set a new refresh cookie after login or refresh.
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE, tokens.getRefreshToken())
                .httpOnly(true) // JavaScript cannot read this cookie.
                .secure(request.isSecure()) // Set Secure when the request uses HTTPS.
                .sameSite("Lax") // Skip this cookie on cross-site POST requests.
                .path("/api/v1/auth") // Send the cookie only to auth routes.
                .maxAge(JwtService.REFRESH_TTL) // Expire the cookie when the refresh token expires.
                .build();

        // Put the access token in JSON and the refresh token in the cookie.
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .header(HttpHeaders.CACHE_CONTROL, "no-store") // Do not cache the token response.
                .body(ApiResponse.<AuthenticationResponse>builder()
                        .success(true)
                        .message(message)
                        .data(tokens)
                        .build());
    }

    @SecurityRequirements
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken, HttpServletRequest request) {
        // The browser can send the refresh cookie on its own, so check Origin.
        if (refreshToken != null) {
            requireTrustedOrigin(request.getHeader(HttpHeaders.ORIGIN));
        }
        authService.logout(refreshToken);
        // Use the same name and path as the login cookie.
        ResponseCookie clearedCookie = ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite("Lax")
                .path("/api/v1/auth")
                .maxAge(0) // Tell the browser to delete the cookie.
                .build();

        // Return 204 and send the cookie to the browser.
        return ResponseEntity.noContent()
                //toString to change from object to String
                .header(HttpHeaders.SET_COOKIE, clearedCookie.toString())
                .build();
    }
}
