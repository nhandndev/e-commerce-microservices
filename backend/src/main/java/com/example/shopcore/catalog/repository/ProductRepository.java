package com.example.shopcore.catalog.repository;

import java.util.Optional;
import java.util.UUID;

import com.example.shopcore.catalog.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    Page<Product> findByActiveTrueAndNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Product> findByActiveTrueAndCategoryIdAndNameContainingIgnoreCase(
            UUID categoryId, String name, Pageable pageable);

    Optional<Product> findByIdAndActiveTrue(UUID id);
    boolean existsByCategoryIdAndActiveTrue(UUID categoryId);
}
