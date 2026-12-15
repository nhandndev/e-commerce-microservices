package com.example.shopcore.inventory.service;

import java.util.UUID;

import com.example.shopcore.catalog.entity.Product;
import com.example.shopcore.catalog.event.ProductChangedEvent;
import com.example.shopcore.inventory.dto.request.StockAdjustmentRequest;
import com.example.shopcore.inventory.dto.response.StockAdjustmentResponse;
import com.example.shopcore.inventory.dto.response.StockResultResponse;
import com.example.shopcore.inventory.entity.StockAdjustment;
import com.example.shopcore.inventory.repository.StockAdjustmentRepository;
import com.example.shopcore.catalog.repository.ProductRepository;
import com.example.shopcore.common.api.PageResponse;
import com.example.shopcore.common.exception.AppException;
import com.example.shopcore.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final ProductRepository productRepository;
    private final StockAdjustmentRepository stockAdjustmentRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public StockResultResponse adjustStock(UUID productId, StockAdjustmentRequest request) {
        if (request.getDelta() == 0) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        long newStock = (long) product.getStock() + request.getDelta();
        if (newStock < 0) {
            throw new AppException(ErrorCode.STOCK_INSUFFICIENT);
        }
        if (newStock > Integer.MAX_VALUE) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }
        product.setStock((int) newStock);
        product = productRepository.save(product);
        UUID actorId = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
        StockAdjustment stockAdjustment = StockAdjustment.builder()
                .productId(product.getId())
                .reason(request.getReason())
                .delta(request.getDelta())
                .actorId(actorId)
                .build();
        stockAdjustment = stockAdjustmentRepository.save(stockAdjustment);
        eventPublisher.publishEvent(new ProductChangedEvent(product.getId()));
        return StockResultResponse.builder()
                .productId(product.getId())
                .stock(product.getStock())
                .adjustmentId(stockAdjustment.getId())
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponse<StockAdjustmentResponse> listStockAdjustmentsByProductId(UUID productId, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }
        if (!productRepository.existsById(productId)) {
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        PageRequest pageRequest = PageRequest.of(page, size, sort);
        Page<StockAdjustmentResponse> adjustments = stockAdjustmentRepository.findByProductId(productId, pageRequest)
                .map(adjustment -> buildStockAdjustmentResponse(adjustment));

        return PageResponse.<StockAdjustmentResponse>builder()
                .page(adjustments.getNumber())
                .size(adjustments.getSize())
                .sort("createdAt,desc")
                .totalElements(adjustments.getTotalElements())
                .totalPages(adjustments.getTotalPages())
                .content(adjustments.getContent())
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponse<StockAdjustmentResponse> listStockAdjustments(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        PageRequest pageRequest = PageRequest.of(page, size, sort);
        Page<StockAdjustmentResponse> adjustments = stockAdjustmentRepository.findAll(pageRequest)
                .map(adjustment -> buildStockAdjustmentResponse(adjustment));

        return PageResponse.<StockAdjustmentResponse>builder()
                .page(adjustments.getNumber())
                .size(adjustments.getSize())
                .sort("createdAt,desc")
                .totalElements(adjustments.getTotalElements())
                .totalPages(adjustments.getTotalPages())
                .content(adjustments.getContent())
                .build();
    }

    private StockAdjustmentResponse buildStockAdjustmentResponse(StockAdjustment adjustment) {
        return StockAdjustmentResponse.builder()
                .id(adjustment.getId())
                .productId(adjustment.getProductId())
                .delta(adjustment.getDelta())
                .reason(adjustment.getReason())
                .actorId(adjustment.getActorId())
                .createdAt(adjustment.getCreatedAt())
                .build();
    }
}
