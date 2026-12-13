package com.example.shopcore.catalog.controller;

import java.util.List;
import java.util.UUID;

import com.example.shopcore.catalog.dto.request.ProductRequest;
import com.example.shopcore.catalog.dto.response.AdminProductResponse;
import com.example.shopcore.catalog.dto.response.ProductResponse;
import com.example.shopcore.catalog.entity.Product;
import com.example.shopcore.catalog.service.ProductService;
import com.example.shopcore.common.api.ApiResponse;
import com.example.shopcore.common.api.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class ProductController {
    private final ProductService productService;

    @GetMapping("/products")
    public ApiResponse<PageResponse<ProductResponse>> listActiveProducts(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort) {
        PageResponse<ProductResponse> pageResponse = productService.listActiveProducts(name, page, size, sort);
        return ApiResponse.<PageResponse<ProductResponse>>builder()
                .success(true)
                .data(pageResponse)
                .build();
    }

    @GetMapping("/products/{id}")
    public ApiResponse<ProductResponse> getActiveProduct(@PathVariable UUID id) {
        return ApiResponse.<ProductResponse>builder()
                .success(true)
                .data(productService.getActiveProduct(id))
                .build();
    }

    @GetMapping("/admin/products")
    public ApiResponse<List<AdminProductResponse>> listAdminProducts() {
        return ApiResponse.<List<AdminProductResponse>>builder()
                .success(true)
                .data(productService.listAdminProducts())
                .build();
    }

    @GetMapping("/admin/products/{id}")
    public ApiResponse<AdminProductResponse> getAdminProduct(@PathVariable UUID id) {
        return ApiResponse.<AdminProductResponse>builder()
                .success(true)
                .data(productService.getAdminProduct(id))
                .build();
    }

    @PostMapping("/admin/products")
    public ResponseEntity<ApiResponse<AdminProductResponse>> createAdminProduct(@Valid @RequestBody ProductRequest request) {
        Product product = productService.createAdminProduct(request);
        ApiResponse<AdminProductResponse> response = ApiResponse.<AdminProductResponse>builder()
                .success(true)
                .message("Product created.")
                .data(productService.buildAdminProductResponse(product))
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/admin/products/{id}")
    public ApiResponse<AdminProductResponse> updateAdminProduct(
            @PathVariable UUID id, @Valid @RequestBody ProductRequest request) {
        Product product = productService.updateAdminProduct(id, request);
        return ApiResponse.<AdminProductResponse>builder()
                .success(true)
                .message("Product updated.")
                .data(productService.buildAdminProductResponse(product))
                .build();
    }

    @DeleteMapping("/admin/products/{id}")
    public ResponseEntity<Void> deactivateAdminProduct(@PathVariable UUID id) {
        productService.deactivateAdminProduct(id);
        return ResponseEntity.noContent().build();
    }
}
