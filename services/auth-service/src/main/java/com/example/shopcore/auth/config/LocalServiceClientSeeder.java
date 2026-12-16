package com.example.shopcore.auth.config;

import com.example.shopcore.auth.entity.ServiceClient;
import com.example.shopcore.auth.repository.ServiceClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("local")
@RequiredArgsConstructor
public class LocalServiceClientSeeder implements ApplicationRunner {
    private final ServiceClientRepository serviceClientRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${shopcore.service.order.client-id:order-service}")
    private String orderClientId;

    @Value("${shopcore.service.order.client-secret:}")
    private String orderClientSecret;

    @Value("${shopcore.service.order.scopes:notification:create}")
    private String orderScopes;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (orderClientSecret == null || orderClientSecret.isBlank()) {
            return;
        }

        if (serviceClientRepository.findByClientIdAndActiveTrue(orderClientId).isPresent()) {
            return;
        }

        ServiceClient serviceClient = ServiceClient.builder()
                .clientId(orderClientId)
                .clientSecretHash(passwordEncoder.encode(orderClientSecret))
                .scopes(orderScopes)
                .active(true)
                .build();
        serviceClientRepository.save(serviceClient);
    }
}
