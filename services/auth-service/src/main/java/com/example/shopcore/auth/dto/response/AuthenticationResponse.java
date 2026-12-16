package com.example.shopcore.auth.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AuthenticationResponse {
    @JsonIgnore
    private String refreshToken;
    private String accessToken;
    private boolean authenticated;
}
