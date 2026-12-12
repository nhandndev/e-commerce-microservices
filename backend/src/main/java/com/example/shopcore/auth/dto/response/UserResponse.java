package com.example.shopcore.auth.dto.response;

import com.example.shopcore.auth.enums.RoleName;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Builder
public class UserResponse {
    private UUID id;
    private String username;
    private String fullname;
    private String email;
    @Builder.Default
    private Set<RoleName> roles = new HashSet<>();
}
