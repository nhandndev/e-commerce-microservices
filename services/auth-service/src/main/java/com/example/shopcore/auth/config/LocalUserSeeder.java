package com.example.shopcore.auth.config;

import java.util.HashSet;
import java.util.Set;

import com.example.shopcore.auth.entity.Role;
import com.example.shopcore.auth.entity.User;
import com.example.shopcore.auth.enums.RoleName;
import com.example.shopcore.auth.repository.RoleRepository;
import com.example.shopcore.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("local")
@RequiredArgsConstructor
public class LocalUserSeeder implements ApplicationRunner {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        createUserIfMissing("user", "user@shopcore.test", "user@123", "Demo User", RoleName.USER);
        createUserIfMissing("admin", "admin@shopcore.test", "admin@123", "Demo Admin", RoleName.ADMIN);
    }

    private void createUserIfMissing(
            String username, String email, String password, String fullName, RoleName roleName) {
        if (userRepository.existsByUsername(username) || userRepository.existsByEmail(email)) {
            return;
        }

        Role role = roleRepository.findByRoleName(roleName)
                .orElseThrow(() -> new IllegalStateException("Missing local seed role: " + roleName));

        User user = User.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .fullName(fullName)
                .roles(new HashSet<>(Set.of(role)))
                .build();
        userRepository.save(user);
    }
}
