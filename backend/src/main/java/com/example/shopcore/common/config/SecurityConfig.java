package com.example.shopcore.common.config;

import java.time.Instant;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.example.shopcore.auth.repository.InvalidatedTokenRepository;
import com.example.shopcore.auth.service.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        var roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");

        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);

        return http
                .csrf(csrf -> csrf.ignoringRequestMatchers(
                        "/api/v1/auth/register", "/api/v1/auth/login", "/api/v1/auth/refresh", "/api/v1/auth/logout",
                        "/api/v1/admin/categories", "/api/v1/admin/categories/*",
                        "/api/v1/admin/products", "/api/v1/admin/products/*",
                        "/api/v1/admin/stock-adjustments/products/*",
                        "/api/v1/admin/orders/*/status",
                        "/api/v1/cart", "/api/v1/cart/items", "/api/v1/cart/items/*",
                        "/api/v1/orders/checkout", "/api/v1/orders/*/cancel"))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/register",
                                "/api/v1/auth/login", "/api/v1/auth/refresh", "/api/v1/auth/logout").permitAll()
                        .requestMatchers(HttpMethod.GET, "/actuator/health", "/actuator/info",
                                "/api/v1/categories", "/api/v1/products", "/api/v1/products/*").permitAll()
                        .requestMatchers("/api/v1/admin/stock-adjustments/products",
                                "/api/v1/admin/stock-adjustments/products/*").hasRole("ADMIN")
                        .requestMatchers("/api/v1/admin/orders", "/api/v1/admin/orders/*",
                                "/api/v1/admin/orders/*/status").hasRole("ADMIN")
                        .requestMatchers("/api/v1/admin/categories", "/api/v1/admin/categories/*",
                        "/api/v1/admin/products", "/api/v1/admin/products/*")
                                .hasAnyRole("PRODUCT_MANAGER", "ADMIN")
                        .requestMatchers("/api/v1/cart", "/api/v1/cart/items", "/api/v1/cart/items/*")
                                .hasRole("USER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/orders", "/api/v1/orders/*").hasRole("USER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/notifications").hasRole("USER")
                        .requestMatchers(HttpMethod.POST, "/api/v1/orders/checkout", "/api/v1/orders/*/cancel")
                                .hasRole("USER")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)))
                .build();
    }

    @Bean
    public SecretKey jwtSigningKey(@Value("${SHOPCORE_JWT_SECRET}") String secret) {
        byte[] bytes = Base64.getDecoder().decode(secret);
        if (bytes.length < 32) {
            throw new IllegalArgumentException("SHOPCORE_JWT_SECRET must encode at least 32 bytes.");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey signingKey, InvalidatedTokenRepository invalidatedTokens) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(signingKey).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(JwtService.ISSUER),
                jwt -> {
                    if ("access".equals(jwt.getClaimAsString("token_use"))
                            && jwt.getExpiresAt() != null && jwt.getExpiresAt().isAfter(Instant.now())
                            && jwt.getId() != null && !invalidatedTokens.existsById(jwt.getId())) {
                        return OAuth2TokenValidatorResult.success();
                    }
                    return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
                }));
        return decoder;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
