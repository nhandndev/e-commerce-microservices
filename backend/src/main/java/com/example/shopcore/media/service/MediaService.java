package com.example.shopcore.media.service;

import com.example.shopcore.catalog.entity.Product;
import com.example.shopcore.catalog.repository.ProductRepository;
import com.example.shopcore.common.exception.AppException;
import com.example.shopcore.common.exception.ErrorCode;
import com.example.shopcore.media.entity.ProductMedia;
import com.example.shopcore.media.repository.ProductMediaRepository;
import com.example.shopcore.media.storage.MediaStorage;
import jakarta.transaction.Transactional;
import com.example.shopcore.media.dto.response.ProductMediaResponse;
import com.example.shopcore.media.dto.response.MediaContentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.io.IOException;
import java.util.UUID;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Slf4j
public class MediaService {
    private static final String PRODUCT_DETAIL_CACHE_PREFIX = "shopcore:catalog:product:";
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp");
    private final ProductRepository productRepository;
    private final ProductMediaRepository productMediaRepository;
    private final MediaStorage mediaStorage;
    private final StringRedisTemplate stringRedisTemplate;
    @Transactional
    public List<ProductMediaResponse> uploadProductImages(
            UUID productId, List<MultipartFile> files) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        if (!product.isActive()) {
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        if (files == null || files.isEmpty()) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }
        long currentImageCount = productMediaRepository.countByProductId(productId);
        if (currentImageCount + files.size() > 10) {
            throw new AppException(ErrorCode.CONFLICT);
        }
        List<ProductMedia> savedImages = new ArrayList<>();
        try {
            int sortOrder = (int) currentImageCount;
            for (MultipartFile file : files) {
                if (file == null || file.isEmpty()) {
                    throw new AppException(ErrorCode.BAD_REQUEST);
                }
                byte[] fileBytes = file.getBytes();
                String contentType = file.getContentType();
                if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
                    throw new AppException(ErrorCode.UNSUPPORTED_MEDIA_TYPE);
                }
                if (fileBytes.length > MAX_FILE_SIZE) {
                    throw new AppException(ErrorCode.PAYLOAD_TOO_LARGE);
                }
                UUID mediaId = UUID.randomUUID();
                String objectKey = "products/" + productId + "/" + mediaId;
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status == STATUS_ROLLED_BACK) {
                            try {
                                mediaStorage.deleteFile(objectKey);
                            } catch (RuntimeException exception) {
                                log.error("Could not remove S3 object after upload rollback: {}", objectKey, exception);
                            }
                        }
                    }
                });
                mediaStorage.uploadFile(objectKey, fileBytes, contentType);
                ProductMedia image = ProductMedia.builder()
                        .id(mediaId)
                        .productId(product.getId())
                        .objectKey(objectKey)
                        .contentType(contentType)
                        .sizeBytes((long) fileBytes.length)
                        .sortOrder(sortOrder)
                        .isPrimary(currentImageCount == 0 && sortOrder == 0)
                        .build();
                ProductMedia savedImage = productMediaRepository.save(image);
                savedImages.add(savedImage);
                stringRedisTemplate.delete(PRODUCT_DETAIL_CACHE_PREFIX + productId);
                sortOrder++;
            }
            return savedImages.stream().map(image -> buildProductMediaResponse(image)).toList();
        } catch (IOException exception) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }
    }

    public ProductMediaResponse buildProductMediaResponse(ProductMedia productMedia) {
        return ProductMediaResponse.builder()
                .id(productMedia.getId())
                .productId(productMedia.getProductId())
                .contentType(productMedia.getContentType())
                .sizeBytes(productMedia.getSizeBytes())
                .sortOrder(productMedia.getSortOrder())
                .primary(productMedia.getIsPrimary())
                .imageUrl("/api/v1/media/" + productMedia.getId() + "/content")
                .build();
    }

    public MediaContentResponse readProductImage(UUID mediaId) {
        ProductMedia productMedia = productMediaRepository.findById(mediaId)
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));

        Product product = productRepository.findById(productMedia.getProductId())
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        if (!product.isActive()) {
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        byte[] content = mediaStorage.readFile(productMedia.getObjectKey());
        return new MediaContentResponse(content, productMedia.getContentType());
    }

    @Transactional
    public ProductMediaResponse updatePrimaryProductImage(UUID productId, UUID mediaId) {
        ProductMedia selectedImage = productMediaRepository
                .findByIdAndProductId(mediaId, productId)
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));

        ProductMedia currentPrimary = productMediaRepository.findByProductIdAndIsPrimaryTrue(productId)
                .orElse(null);
        if (currentPrimary != null) {
            currentPrimary.setIsPrimary(false);
            productMediaRepository.save(currentPrimary);
            productMediaRepository.flush();
        }

        selectedImage.setIsPrimary(true);
        ProductMedia savedImage = productMediaRepository.save(selectedImage);
        stringRedisTemplate.delete(PRODUCT_DETAIL_CACHE_PREFIX + productId);
        return buildProductMediaResponse(savedImage);
    }

    @Transactional
    public void deleteProductImage(UUID productId ,UUID imageId) {
        ProductMedia selectedImage = productMediaRepository
                .findByIdAndProductId(imageId, productId)
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));
        if(selectedImage.getIsPrimary()) {
            List<ProductMedia> remainImages = productMediaRepository.findAllByProductIdOrderBySortOrderAscIdAsc(productId).stream()
                    .filter(image -> !image.getId().equals(imageId)).toList();
            if (!remainImages.isEmpty()) {
                updatePrimaryProductImage(productId, remainImages.get(0).getId());
            }
        }
        mediaStorage.deleteFile(selectedImage.getObjectKey());
        productMediaRepository.delete(selectedImage);
        stringRedisTemplate.delete(PRODUCT_DETAIL_CACHE_PREFIX + productId);
    }

}
