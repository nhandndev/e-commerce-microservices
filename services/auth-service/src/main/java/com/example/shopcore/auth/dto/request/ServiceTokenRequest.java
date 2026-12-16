package com.example.shopcore.auth.dto.request;

import lombok.*;
import jakarta.validation.constraints.NotBlank;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ServiceTokenRequest {
    @NotBlank
    private String grantType;
    @NotBlank
    private String clientId;
    @NotBlank
    private String clientSecret;
    @NotBlank
    private String scope;

}
