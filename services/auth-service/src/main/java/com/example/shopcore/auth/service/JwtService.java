package com.example.shopcore.auth.service;

import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import com.example.shopcore.auth.dto.response.AuthenticationResponse;
import com.example.shopcore.auth.entity.User;
import com.example.shopcore.auth.repository.InvalidatedTokenRepository;
import com.example.shopcore.common.exception.AppException;
import com.example.shopcore.common.exception.ErrorCode;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JwtService {
    public static final String ISSUER = "shopcore";
    private static final Duration ACCESS_TTL = Duration.ofMinutes(15);
    public static final Duration REFRESH_TTL = Duration.ofDays(7);

    private final SecretKey signingKey;
    private final InvalidatedTokenRepository invalidatedTokens;

    public AuthenticationResponse issueAccessAndRefreshTokens(User user) {
        Instant now = Instant.now();
        String accessTokenId = UUID.randomUUID().toString();

        JWTClaimsSet access = buildTokenClaims(user, accessTokenId, now, ACCESS_TTL)
                .claim("actor_type", "USER")
                .claim("token_type", "access")
                .claim("roles", user.getRoles().stream().map(role -> role.getRoleName().name()).toList())
                .build();
        JWTClaimsSet refresh = buildTokenClaims(user, UUID.randomUUID().toString(), now, REFRESH_TTL)
                .claim("actor_type", "USER")
                .claim("token_type", "refresh")
                .claim("access_jti", accessTokenId)
                .build();

        return AuthenticationResponse.builder()
                .accessToken(signToken(access))
                .refreshToken(signToken(refresh))
                .authenticated(true)
                .build();
    }

    public String issueServiceToken(String clientId, String scope) {
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .jwtID(UUID.randomUUID().toString())
                .issuer(ISSUER)
                .subject(clientId)
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plus(Duration.ofMinutes(5))))
                .claim("actor_type", "SERVICE")
                .claim("token_type", "service")
                .claim("scope", scope)
                .build();
        return signToken(claims);
    }

    public JWTClaimsSet readAccessToken(String token) {
        JWTClaimsSet claims = parseAndValidateToken(token, "access");
        if (invalidatedTokens.existsById(claims.getJWTID())) {
            throw new AppException(ErrorCode.AUTH_TOKEN_INVALID);
        }
        return claims;
    }

    public RefreshTokenClaims readRefreshToken(String token) {
        JWTClaimsSet claims = parseAndValidateToken(token, "refresh");
        try {
            String accessTokenId = claims.getStringClaim("access_jti");
            if (accessTokenId == null) {
                throw new AppException(ErrorCode.AUTH_TOKEN_INVALID);
            }
            return new RefreshTokenClaims(UUID.fromString(claims.getSubject()), claims.getJWTID(),
                    accessTokenId, claims.getExpirationTime().toInstant());
        } catch (ParseException | IllegalArgumentException exception) {
            throw new AppException(ErrorCode.AUTH_TOKEN_INVALID);
        }
    }

    private JWTClaimsSet parseAndValidateToken(String token, String expectedUse) {
        if (token == null || token.isBlank()) {
            throw new AppException(ErrorCode.AUTH_TOKEN_INVALID);
        }

        try {
            SignedJWT jwt = SignedJWT.parse(token);
            if (!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm())
                    || !jwt.verify(new MACVerifier(signingKey.getEncoded()))) {
                throw new AppException(ErrorCode.AUTH_TOKEN_INVALID);
            }

            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            if (!ISSUER.equals(claims.getIssuer()) || !expectedUse.equals(claims.getStringClaim("token_type"))
                    || claims.getSubject() == null || claims.getJWTID() == null
                    || claims.getExpirationTime() == null) {
                throw new AppException(ErrorCode.AUTH_TOKEN_INVALID);
            }

            if (!claims.getExpirationTime().toInstant().isAfter(Instant.now())) {
                throw new AppException(ErrorCode.AUTH_TOKEN_EXPIRED);
            }
            return claims;
        } catch (ParseException | JOSEException | IllegalArgumentException exception) {
            throw new AppException(ErrorCode.AUTH_TOKEN_INVALID);
        }
    }

    private JWTClaimsSet.Builder buildTokenClaims(User user, String tokenId, Instant issuedAt, Duration tokenLifetime) {
        return new JWTClaimsSet.Builder()
                .jwtID(tokenId)
                .issuer(ISSUER)
                .subject(user.getId().toString())
                .issueTime(Date.from(issuedAt))
                .expirationTime(Date.from(issuedAt.plus(tokenLifetime)));
    }

    private String signToken(JWTClaimsSet claims) {
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        try {
            jwt.sign(new MACSigner(signingKey.getEncoded()));
            return jwt.serialize();
        } catch (JOSEException exception) {
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    public record RefreshTokenClaims(UUID userId, String refreshTokenId, String accessTokenId, Instant expiresAt) {}
}
