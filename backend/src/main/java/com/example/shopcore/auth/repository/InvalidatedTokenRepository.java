package com.example.shopcore.auth.repository;

import java.time.Instant;

import com.example.shopcore.auth.entity.InvalidatedToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InvalidatedTokenRepository extends JpaRepository<InvalidatedToken, String> {
    @Modifying
    @Query(value = """
            insert into invalidated_tokens (id, expires_at) values (:id, :expiresAt)
            on conflict (id) do nothing
            """ , nativeQuery = true)
    int invalidate(@Param("id") String id, @Param("expiresAt") Instant expiresAt);

    Boolean existsByIdToken(String token);
}
