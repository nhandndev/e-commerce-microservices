package com.example.shopcore.catalog.controller;

import java.util.List;
import java.util.UUID;

import com.example.shopcore.catalog.dto.request.CreateAdminProductRequest;
import com.example.shopcore.catalog.dto.request.UpdateAdminProductRequest;
import com.example.shopcore.catalog.dto.response.AdminProductResponse;
import com.example.shopcore.catalog.dto.response.ProductResponse;
import com.example.shopcore.catalog.service.ProductService;
import com.example.shopcore.common.api.ApiResponse;
import com.example.shopcore.common.api.PageResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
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

    @SecurityRequirements
    @GetMapping("/products")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> listActiveProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort) {
        ApiResponse<PageResponse<ProductResponse>> response = ApiResponse.<PageResponse<ProductResponse>>builder()
                .success(true)
                .data(productService.listActiveProducts(name, categoryId, page, size, sort))
                .build();
        return ResponseEntity.ok(response);
    }

    @SecurityRequirements
    @GetMapping("/products/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getActiveProductDetail(@PathVariable("id") UUID productId) {
        ApiResponse<ProductResponse> response = ApiResponse.<ProductResponse>builder()
                .success(true)
                .data(productService.getActiveProductDetail(productId))
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/products")
    public ResponseEntity<ApiResponse<List<AdminProductResponse>>> listAdminProducts() {
        ApiResponse<List<AdminProductResponse>> response = ApiResponse.<List<AdminProductResponse>>builder()
                .success(true)
                .data(productService.listAdminProducts())
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/products/{id}")
    public ResponseEntity<ApiResponse<AdminProductResponse>> getAdminProductDetail(@PathVariable("id") UUID productId) {
        ApiResponse<AdminProductResponse> response = ApiResponse.<AdminProductResponse>builder()
                .success(true)
                .data(productService.getAdminProductDetail(productId))
                .build();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/admin/products")
    public ResponseEntity<ApiResponse<AdminProductResponse>> createAdminProduct(
            @Valid @RequestBody CreateAdminProductRequest request) {
        ApiResponse<AdminProductResponse> response = ApiResponse.<AdminProductResponse>builder()
                .success(true)
                .message("Product created.")
                .data(productService.createAdminProduct(request))
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/admin/products/{id}")
    public ResponseEntity<ApiResponse<AdminProductResponse>> updateAdminProduct(
            @PathVariable("id") UUID productId, @Valid @RequestBody UpdateAdminProductRequest request) {
        ApiResponse<AdminProductResponse> response = ApiResponse.<AdminProductResponse>builder()
                .success(true)
                .message("Product updated.")
                .data(productService.updateAdminProduct(productId, request))
                .build();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/admin/products/{id}")
    public ResponseEntity<Void> deactivateAdminProduct(@PathVariable("id") UUID productId) {
        productService.deactivateAdminProduct(productId);
        return ResponseEntity.noContent().build();
    }
}
