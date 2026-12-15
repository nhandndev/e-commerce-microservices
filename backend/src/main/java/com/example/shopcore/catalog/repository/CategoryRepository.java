package com.example.shopcore.catalog.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.example.shopcore.catalog.entity.Category;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Category c where c.id = :id")
    Optional<Category> findCategoryByIdWithWriteLock(@Param("id") UUID categoryId);

    List<Category> findAllByActiveTrueOrderByNameAscIdAsc();
}
