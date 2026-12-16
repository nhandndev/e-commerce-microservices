package com.example.shopcore.auth.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "invalidated_tokens")
@Getter
@NoArgsConstructor
public class InvalidatedToken {
    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
}
