package com.example.shopcore.auth.service;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;

import com.example.shopcore.auth.dto.request.RegisterRequest;
import com.example.shopcore.auth.dto.response.UserResponse;
import com.example.shopcore.auth.entity.Role;
import com.example.shopcore.auth.entity.User;
import com.example.shopcore.auth.enums.RoleName;
import com.example.shopcore.auth.repository.RoleRepository;
import com.example.shopcore.auth.repository.UserRepository;
import com.example.shopcore.common.exception.AppException;
import com.example.shopcore.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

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
}
