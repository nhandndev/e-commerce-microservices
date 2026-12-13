package com.example.shopcore.catalog.controller;

import java.util.List;
import java.util.UUID;

import com.example.shopcore.catalog.dto.request.CategoryRequest;
import com.example.shopcore.catalog.dto.response.CategoryResponse;
import com.example.shopcore.catalog.service.CategoryService;
import com.example.shopcore.common.api.ApiResponse;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class CategoryController {
    private final CategoryService categoryService;

    @GetMapping("/categories")
    public ApiResponse<List<CategoryResponse>> listActiveCategories() {
        return ApiResponse.<List<CategoryResponse>>builder()
                .success(true)
                .data(categoryService.listActiveCategories())
                .build();
    }

    @GetMapping("/admin/categories")
    public ApiResponse<List<CategoryResponse>> listAdminCategories() {
        return ApiResponse.<List<CategoryResponse>>builder()
                .success(true)
                .data(categoryService.listAdminCategories())
                .build();
    }

    @PostMapping("/admin/categories")
    public ResponseEntity<ApiResponse<CategoryResponse>> createAdminCategory(@Valid @RequestBody CategoryRequest request) {
        ApiResponse<CategoryResponse> response = ApiResponse.<CategoryResponse>builder()
                .success(true)
                .message("Category created.")
                .data(categoryService.createAdminCategory(request))
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/admin/categories/{id}")
    public ApiResponse<CategoryResponse> updateAdminCategory(
            @PathVariable UUID id, @Valid @RequestBody CategoryRequest request) {
        return ApiResponse.<CategoryResponse>builder()
                .success(true)
                .message("Category updated.")
                .data(categoryService.updateAdminCategory(id, request))
                .build();
    }

    @DeleteMapping("/admin/categories/{id}")
    public ResponseEntity<Void> deactivateAdminCategory(@PathVariable UUID id) {
        categoryService.deactivateAdminCategory(id);
        return ResponseEntity.noContent().build();
    }
}
