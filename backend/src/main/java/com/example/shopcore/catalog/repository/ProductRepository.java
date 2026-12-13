package com.example.shopcore.catalog.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.example.shopcore.catalog.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    List<Product> findAllByActiveTrueOrderByIdAsc();
    Optional<Product> findByIdAndActiveTrue(UUID id);
    boolean existsByCategoryIdAndActiveTrue(UUID categoryId);
}
