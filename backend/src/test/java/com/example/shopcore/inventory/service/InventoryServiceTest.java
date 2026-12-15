package com.example.shopcore.inventory.service;

import java.util.Optional;
import java.util.UUID;

import com.example.shopcore.catalog.entity.Product;
import com.example.shopcore.catalog.repository.ProductRepository;
import com.example.shopcore.common.exception.AppException;
import com.example.shopcore.common.exception.ErrorCode;
import com.example.shopcore.inventory.dto.request.StockAdjustmentRequest;
import com.example.shopcore.inventory.repository.StockAdjustmentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class InventoryServiceTest {

    @Test
    void insufficientStockDoesNotChangeStockOrWriteHistory() {
        ProductRepository products = mock(ProductRepository.class);
        StockAdjustmentRepository adjustments = mock(StockAdjustmentRepository.class);
        ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
        InventoryService inventoryService = new InventoryService(products, adjustments, events);

        UUID productId = UUID.randomUUID();
        Product product = new Product();
        product.setStock(1);
        when(products.findById(productId)).thenReturn(Optional.of(product));

        StockAdjustmentRequest request = new StockAdjustmentRequest();
        request.setDelta(-2);

        assertThatThrownBy(() -> inventoryService.adjustStock(productId, request))
                .isInstanceOfSatisfying(AppException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.STOCK_INSUFFICIENT));
        assertThat(product.getStock()).isEqualTo(1);
        verifyNoInteractions(adjustments, events);
    }
}
