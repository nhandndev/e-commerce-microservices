package com.example.shopcore.media.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.example.shopcore.media.entity.ProductMedia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductMediaRepository extends JpaRepository<ProductMedia, UUID> {
    List<ProductMedia> findAllByProductIdOrderBySortOrderAscIdAsc(UUID productId);

    Optional<ProductMedia> findByIdAndProductId(UUID mediaId, UUID productId);

    Optional<ProductMedia> findByProductIdAndIsPrimaryTrue(UUID productId);

    long countByProductId(UUID productId);
}
