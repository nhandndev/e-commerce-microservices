package com.example.shopcore.common.config;

import java.time.Instant;
import java.util.Base64;
import java.util.Collection;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.example.shopcore.auth.repository.InvalidatedTokenRepository;
import com.example.shopcore.auth.service.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {
    private static final String[] PUBLIC_POST_PATHS = {
            "/api/v1/auth/register", "/api/v1/auth/login", "/api/v1/auth/refresh", "/api/v1/auth/logout",
            "/oauth2/token"
    };
    private static final String[] PUBLIC_GET_PATHS = {
            "/actuator/health", "/actuator/info", "/api/v1/categories", "/api/v1/products", "/api/v1/products/*"
    };
    private static final String[] SWAGGER_GET_PATHS = {
            "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**"
    };
    private static final String[] ADMIN_ONLY_PATHS = {
            "/api/v1/admin/stock-adjustments/products", "/api/v1/admin/stock-adjustments/products/*",
            "/api/v1/admin/orders", "/api/v1/admin/orders/*", "/api/v1/admin/orders/*/status"
    };
    private static final String[] CATALOG_MANAGEMENT_PATHS = {
            "/api/v1/admin/categories", "/api/v1/admin/categories/*",
            "/api/v1/admin/products", "/api/v1/admin/products/*"
    };
    private static final String[] USER_CART_PATHS = {
            "/api/v1/cart", "/api/v1/cart/items", "/api/v1/cart/items/*"
    };
    private static final String[] USER_GET_PATHS = {
            "/api/v1/orders", "/api/v1/orders/*", "/api/v1/notifications"
    };
    private static final String[] USER_POST_PATHS = {
            "/api/v1/orders/checkout", "/api/v1/orders/*/cancel"
    };

    private static final String[] CSRF_IGNORED_PATHS = {
            "/api/v1/auth/register", "/api/v1/auth/login", "/api/v1/auth/refresh", "/api/v1/auth/logout",
            "/oauth2/token",
            "/api/v1/admin/categories", "/api/v1/admin/categories/*",
            "/api/v1/admin/products", "/api/v1/admin/products/*",
            "/api/v1/admin/stock-adjustments/products/*",
            "/api/v1/admin/orders/*/status",
            "/api/v1/cart", "/api/v1/cart/items", "/api/v1/cart/items/*",
            "/api/v1/orders/checkout", "/api/v1/orders/*/cancel"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            UrlBasedCorsConfigurationSource corsConfigurationSource,
            JwtDecoder jwtDecoder,
            JwtAuthenticationConverter converter) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .csrf(csrf -> csrf.ignoringRequestMatchers(CSRF_IGNORED_PATHS))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, PUBLIC_POST_PATHS).permitAll()
                        .requestMatchers(HttpMethod.GET, PUBLIC_GET_PATHS).permitAll()
                        .requestMatchers(HttpMethod.GET, SWAGGER_GET_PATHS).permitAll()
                        .requestMatchers(ADMIN_ONLY_PATHS).hasRole("ADMIN")
                        .requestMatchers(CATALOG_MANAGEMENT_PATHS).hasAnyRole("PRODUCT_MANAGER", "ADMIN")
                        .requestMatchers(USER_CART_PATHS).hasRole("USER")
                        .requestMatchers("/api/v1/auth/me").hasRole("USER")
                        .requestMatchers(HttpMethod.GET, USER_GET_PATHS).hasRole("USER")
                        .requestMatchers(HttpMethod.POST, USER_POST_PATHS).hasRole("USER")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt
                                .decoder(jwtDecoder)
                                .jwtAuthenticationConverter(converter)))
                .build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        var userRoles = new JwtGrantedAuthoritiesConverter();
        userRoles.setAuthoritiesClaimName("roles");
        userRoles.setAuthorityPrefix("ROLE_");

        var serviceScopes = new JwtGrantedAuthoritiesConverter();
        serviceScopes.setAuthoritiesClaimName("scope");
        serviceScopes.setAuthorityPrefix("SCOPE_");

        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> getAuthorities(jwt, userRoles, serviceScopes));
        return converter;
    }

    private Collection<GrantedAuthority> getAuthorities(
            Jwt jwt,
            JwtGrantedAuthoritiesConverter userRoles,
            JwtGrantedAuthoritiesConverter serviceScopes) {
        if ("USER".equals(jwt.getClaimAsString("actor_type"))) {
            return userRoles.convert(jwt);
        }
        if ("SERVICE".equals(jwt.getClaimAsString("actor_type"))) {
            return serviceScopes.convert(jwt);
        }
        return List.of();
    }

    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource(
            @Value("${shopcore.auth.origin:http://localhost:8080}") String trustedOrigin) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of(trustedOrigin));
        cors.setAllowedMethods(List.of("GET", "HEAD", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE, "Idempotency-Key"));
        // Auth refresh and logout can receive the refresh cookie from the frontend.
        cors.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/v1/**", cors);
        return source;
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
                    if (isSupportedToken(jwt)
                            && jwt.getExpiresAt() != null && jwt.getExpiresAt().isAfter(Instant.now())
                            && jwt.getId() != null && !invalidatedTokens.existsById(jwt.getId())) {
                        return OAuth2TokenValidatorResult.success();
                    }
                    return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
                }));
        return decoder;
    }

    private boolean isSupportedToken(Jwt jwt) {
        String actorType = jwt.getClaimAsString("actor_type");
        String tokenType = jwt.getClaimAsString("token_type");
        return ("USER".equals(actorType) && "access".equals(tokenType))
                || ("SERVICE".equals(actorType) && "service".equals(tokenType));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
