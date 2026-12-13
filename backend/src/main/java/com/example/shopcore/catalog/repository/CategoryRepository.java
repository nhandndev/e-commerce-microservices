package com.example.shopcore.catalog.repository;

import java.util.List;
import java.util.UUID;

import com.example.shopcore.catalog.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    List<Category> findAllByActiveTrueOrderByNameAscIdAsc();
}
