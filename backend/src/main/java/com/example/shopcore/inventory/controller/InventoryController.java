package com.example.shopcore.inventory.controller;

import java.util.UUID;

import com.example.shopcore.inventory.dto.request.StockAdjustmentRequest;
import com.example.shopcore.inventory.dto.response.StockAdjustmentResponse;
import com.example.shopcore.inventory.dto.response.StockResultResponse;
import com.example.shopcore.inventory.service.InventoryService;
import com.example.shopcore.common.api.ApiResponse;
import com.example.shopcore.common.api.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/stock-adjustments/products")
public class InventoryController {
    private final InventoryService inventoryService;

    @PostMapping("/{id}")
    public ResponseEntity<ApiResponse<StockResultResponse>> adjustStock(
            @PathVariable("id") UUID productId, @Valid @RequestBody StockAdjustmentRequest request) {
        ApiResponse<StockResultResponse> response = ApiResponse.<StockResultResponse>builder()
                .success(true)
                .message("Stock adjustment successful")
                .data(inventoryService.adjustStock(productId, request))
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PageResponse<StockAdjustmentResponse>>> listStockAdjustmentsByProductId(
            @PathVariable("id") UUID productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        ApiResponse<PageResponse<StockAdjustmentResponse>> response = ApiResponse.<PageResponse<StockAdjustmentResponse>>builder()
                .success(true)
                .data(inventoryService.listStockAdjustmentsByProductId(productId, page, size))
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<StockAdjustmentResponse>>> listStockAdjustments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        ApiResponse<PageResponse<StockAdjustmentResponse>> response = ApiResponse.<PageResponse<StockAdjustmentResponse>>builder()
                .success(true)
                .message("Stock adjustments successful")
                .data(inventoryService.listStockAdjustments(page, size))
                .build();
        return ResponseEntity.ok(response);
    }
}
