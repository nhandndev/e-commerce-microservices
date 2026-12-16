package com.example.shopcore.auth.service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import com.example.shopcore.auth.dto.request.LoginRequest;
import com.example.shopcore.auth.dto.request.RegisterRequest;
import com.example.shopcore.auth.dto.request.ServiceTokenRequest;
import com.example.shopcore.auth.dto.response.AuthenticationResponse;
import com.example.shopcore.auth.dto.response.ServiceTokenResponse;
import com.example.shopcore.auth.dto.response.UserResponse;
import com.example.shopcore.auth.entity.Role;
import com.example.shopcore.auth.entity.ServiceClient;
import com.example.shopcore.auth.entity.User;
import com.example.shopcore.auth.enums.RoleName;
import com.example.shopcore.auth.repository.InvalidatedTokenRepository;
import com.example.shopcore.auth.repository.RoleRepository;
import com.example.shopcore.auth.repository.ServiceClientRepository;
import com.example.shopcore.auth.repository.UserRepository;
import com.example.shopcore.common.exception.AppException;
import com.example.shopcore.common.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final InvalidatedTokenRepository invalidatedTokens;
    private final ServiceClientRepository serviceClientRepository;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.getEmail();
        String username = request.getUsername();

        if (userRepository.existsByEmail(email)) {
            throw new AppException(ErrorCode.AUTH_EMAIL_EXISTS);
        }
        if (userRepository.existsByUsername(username)) {
            throw new AppException(ErrorCode.AUTH_USERNAME_EXISTS);
        }

        Role role = roleRepository.findByRoleName(RoleName.USER)
                .orElseThrow(() -> new AppException(ErrorCode.AUTH_ROLE_NOT_FOUND));
        User user = User.builder()
                .username(username)
                .fullName(request.getFullName())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .roles(new HashSet<>(List.of(role)))
                .build();

        user = userRepository.save(user);

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .roles(List.of(role.getRoleName()))
                .build();
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUserProfile() {

        UUID userId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
        User user = userRepository.findById(userId)
                .filter(account -> account.isActive())
                .orElseThrow(() -> new AppException(ErrorCode.AUTH_TOKEN_INVALID));

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .roles(user.getRoles().stream().map(role -> role.getRoleName()).toList())
                .build();
    }

    @Transactional(readOnly = true)
    public AuthenticationResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.AUTH_INVALID_CREDENTIALS));
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash()) || !user.isActive()) {
            throw new AppException(ErrorCode.AUTH_INVALID_CREDENTIALS);
        }
        return jwtService.issueAccessAndRefreshTokens(user);
    }

    @Transactional
    public AuthenticationResponse refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new AppException(ErrorCode.AUTH_TOKEN_INVALID);
        }

        JwtService.RefreshTokenClaims refreshClaims = jwtService.readRefreshToken(refreshToken);
        if (invalidatedTokens.insertInvalidatedTokenIfAbsent(refreshClaims.refreshTokenId(),refreshClaims.expiresAt()) == 0) {
            throw new AppException(ErrorCode.AUTH_TOKEN_INVALID);
        }//insert row = 0 is already have invalidatedToken

        User user = userRepository.findById(refreshClaims.userId())
                .filter(User -> User.isActive())
                .orElseThrow(() -> new AppException(ErrorCode.AUTH_TOKEN_INVALID));

        invalidatedTokens.insertInvalidatedTokenIfAbsent(refreshClaims.accessTokenId(), refreshClaims.expiresAt());
        return jwtService.issueAccessAndRefreshTokens(user);
    }

    @Transactional
    public void logout(String refreshToken) {
        if(refreshToken == null || refreshToken.isBlank()) {
            return ;
        }
        JwtService.RefreshTokenClaims refreshClaims = jwtService.readRefreshToken(refreshToken);
        invalidatedTokens.insertInvalidatedTokenIfAbsent(refreshClaims.refreshTokenId(), refreshClaims.expiresAt());
        invalidatedTokens.insertInvalidatedTokenIfAbsent(refreshClaims.accessTokenId(), refreshClaims.expiresAt());
        return;
    }
    public ServiceTokenResponse createServiceToken(ServiceTokenRequest request) {
        if (!"client_credentials".equals(request.getGrantType())) {
            throw new AppException(ErrorCode.SERVICE_GRANT_TYPE_INVALID);
        }

        ServiceClient serviceClient = serviceClientRepository
                .findByClientIdAndActiveTrue(request.getClientId())
                .orElseThrow(() -> new AppException(ErrorCode.SERVICE_CLIENT_NOT_FOUND));

        if (!passwordEncoder.matches(request.getClientSecret(), serviceClient.getClientSecretHash())) {
            throw new AppException(ErrorCode.SERVICE_CLIENT_SECRET_INVALID);
        }

        if (!hasRequestedScope(request.getScope(), serviceClient.getScopes())) {
            throw new AppException(ErrorCode.SERVICE_SCOPE_NOT_ALLOWED);
        }

        String serviceToken = jwtService.issueServiceToken(request.getClientId(), request.getScope());
        return ServiceTokenResponse.builder()
                .accessToken(serviceToken)
                .tokenType("Bearer")
                .expiresIn(300) // second
                .scope(request.getScope())
                .build();
    }

    public boolean hasRequestedScope(String requestedScope, String allowedScopes) {
        if(requestedScope == null || allowedScopes == null || allowedScopes.isEmpty()) {
            throw new AppException(ErrorCode.SERVICE_SCOPE_NOT_ALLOWED);
        }
        List<String> requestedScopesList = Arrays.asList(requestedScope.split(" "));
        List<String> allowedScopesList = Arrays.asList(allowedScopes.split(" "));
        return allowedScopesList.containsAll(requestedScopesList);
    }
}
