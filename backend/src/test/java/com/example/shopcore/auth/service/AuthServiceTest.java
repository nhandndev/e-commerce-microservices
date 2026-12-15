package com.example.shopcore.auth.service;

import java.util.Optional;

import com.example.shopcore.auth.dto.request.LoginRequest;
import com.example.shopcore.auth.entity.User;
import com.example.shopcore.auth.repository.UserRepository;
import com.example.shopcore.auth.repository.RoleRepository;
import com.example.shopcore.auth.repository.InvalidatedTokenRepository;
import com.example.shopcore.common.exception.AppException;
import com.example.shopcore.common.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private final UserRepository users = mock(UserRepository.class);
    private final PasswordEncoder passwords = mock(PasswordEncoder.class);
    private final JwtService jwtService = mock(JwtService.class);
    private final AuthService authService = new AuthService(users, mock(RoleRepository.class), passwords,
            jwtService, mock(InvalidatedTokenRepository.class));

    @Test
    void wrongPasswordDoesNotIssueTokens() {
        LoginRequest request = new LoginRequest();
        request.setEmail("user@shopcore.test");
        request.setPassword("wrong-password");
        User user = User.builder().passwordHash("stored-hash").build();
        when(users.findByEmail(request.getEmail())).thenReturn(Optional.of(user));

        when(passwords.matches(request.getPassword(), "stored-hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOfSatisfying(AppException.class, exception ->
                        assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.AUTH_INVALID_CREDENTIALS));
        verifyNoInteractions(jwtService);
    }
}
