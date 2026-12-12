package com.example.shopcore.auth.dto.response;

import com.example.shopcore.auth.enums.RoleName;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
public class UserResponse {
    private UUID id;
    private String username;
    private String fullName;
    private String email;
    @Builder.Default
    private List<RoleName> roles = List.of();
}
