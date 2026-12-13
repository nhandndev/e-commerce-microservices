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

    public AuthenticationResponse issuePair(User user) {
        Instant now = Instant.now();
        String accessId = UUID.randomUUID().toString();

        JWTClaimsSet access = claims(user, accessId, now, ACCESS_TTL)
                .claim("token_use", "access")
                .claim("roles", user.getRoles().stream().map(role -> role.getRoleName().name()).toList())
                .build();
        JWTClaimsSet refresh = claims(user, UUID.randomUUID().toString(), now, REFRESH_TTL)
                .claim("token_use", "refresh")
                .claim("access_jti", accessId)
                .build();

        return AuthenticationResponse.builder()
                .accessToken(sign(access))
                .refreshToken(sign(refresh))
                .authenticated(true)
                .build();
    }

    public JWTClaimsSet readAccessToken(String token) {
        JWTClaimsSet claims = readToken(token, "access");
        if (invalidatedTokens.existsById(claims.getJWTID())) {
            throw new AppException(ErrorCode.AUTH_TOKEN_INVALID);
        }
        return claims;
    }

    public RefreshClaims readRefreshToken(String token) {
        JWTClaimsSet claims = readToken(token, "refresh");
        try {
            String accessId = claims.getStringClaim("access_jti");
            if (accessId == null) {
                throw new AppException(ErrorCode.AUTH_TOKEN_INVALID);
            }
            return new RefreshClaims(UUID.fromString(claims.getSubject()), claims.getJWTID(),
                    accessId, claims.getExpirationTime().toInstant());
        } catch (ParseException | IllegalArgumentException exception) {
            throw new AppException(ErrorCode.AUTH_TOKEN_INVALID);
        }
    }

    private JWTClaimsSet readToken(String token, String expectedUse) {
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
            if (!ISSUER.equals(claims.getIssuer()) || !expectedUse.equals(claims.getStringClaim("token_use"))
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

    private JWTClaimsSet.Builder claims(User user, String id, Instant now, Duration ttl) {
        return new JWTClaimsSet.Builder()
                .jwtID(id)
                .issuer(ISSUER)
                .subject(user.getId().toString())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plus(ttl)));
    }

    private String sign(JWTClaimsSet claims) {
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        try {
            jwt.sign(new MACSigner(signingKey.getEncoded()));
            return jwt.serialize();
        } catch (JOSEException exception) {
            throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    public record RefreshClaims(UUID userId, String refreshId, String accessId, Instant expiresAt) {}
}
