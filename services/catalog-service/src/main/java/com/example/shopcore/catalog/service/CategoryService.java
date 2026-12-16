package com.example.shopcore.catalog.service;

import java.util.List;
import java.util.UUID;

import com.example.shopcore.catalog.dto.request.CategoryRequest;
import com.example.shopcore.catalog.dto.response.CategoryResponse;
import com.example.shopcore.catalog.entity.Category;
import com.example.shopcore.catalog.repository.CategoryRepository;
import com.example.shopcore.catalog.repository.ProductRepository;
import com.example.shopcore.common.exception.AppException;
import com.example.shopcore.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> listActiveCategories() {
        return categoryRepository.findAllByActiveTrueOrderByNameAscIdAsc().stream()
                .map(category -> buildCategoryResponse(category))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> listAdminCategories() {
        return categoryRepository.findAll(Sort.by("name", "id")).stream()
                .map(category -> buildCategoryResponse(category))
                .toList();
    }

    @Transactional
    public CategoryResponse createAdminCategory(CategoryRequest request) {
        Category category = new Category();
        category.setName(request.getName().trim());
        Category savedCategory = categoryRepository.save(category);
        return buildCategoryResponse(savedCategory);
    }

    @Transactional
    public CategoryResponse updateAdminCategory(UUID categoryId, CategoryRequest request) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
        category.setName(request.getName().trim());
        Category savedCategory = categoryRepository.save(category);
        return buildCategoryResponse(savedCategory);
    }

    @Transactional
    public void deactivateAdminCategory(UUID categoryId) {
        Category category = categoryRepository.findCategoryByIdWithWriteLock(categoryId)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
        if (productRepository.existsByCategoryIdAndActiveTrue(categoryId)) {
            throw new AppException(ErrorCode.CONFLICT);
        }
        category.setActive(false);
        categoryRepository.save(category);
    }

    private CategoryResponse buildCategoryResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .active(category.isActive())
                .build();
    }
}
