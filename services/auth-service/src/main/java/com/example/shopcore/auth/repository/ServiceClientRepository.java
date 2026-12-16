package com.example.shopcore.auth.repository;

import java.util.Optional;
import java.util.UUID;

import com.example.shopcore.auth.entity.ServiceClient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceClientRepository extends JpaRepository<ServiceClient, UUID> {
    Optional<ServiceClient> findByClientIdAndActiveTrue(String clientId);
}
