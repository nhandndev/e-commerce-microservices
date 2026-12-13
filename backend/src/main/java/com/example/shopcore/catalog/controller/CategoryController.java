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
    public ApiResponse<List<CategoryResponse>> listActive() {
        return ApiResponse.<List<CategoryResponse>>builder()
                .success(true)
                .data(categoryService.listActive())
                .build();
    }

    @GetMapping("/admin/categories")
    public ApiResponse<List<CategoryResponse>> listAll() {
        return ApiResponse.<List<CategoryResponse>>builder()
                .success(true)
                .data(categoryService.listAll())
                .build();
    }

    @PostMapping("/admin/categories")
    public ResponseEntity<ApiResponse<CategoryResponse>> create(@Valid @RequestBody CategoryRequest request) {
        ApiResponse<CategoryResponse> response = ApiResponse.<CategoryResponse>builder()
                .success(true)
                .message("Category created.")
                .data(categoryService.create(request))
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/admin/categories/{id}")
    public ApiResponse<CategoryResponse> update(
            @PathVariable UUID id, @Valid @RequestBody CategoryRequest request) {
        return ApiResponse.<CategoryResponse>builder()
                .success(true)
                .message("Category updated.")
                .data(categoryService.update(id, request))
                .build();
    }

    @DeleteMapping("/admin/categories/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable UUID id) {
        categoryService.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
