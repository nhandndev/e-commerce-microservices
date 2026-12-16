package com.example.shopcore.auth.dto.response;

import lombok.*;

@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ServiceTokenResponse {
    private String accessToken;
    private String tokenType;
    private long expiresIn;
    private String scope;
}
