package com.example.shopcore.catalog.service;

import java.util.List;
import java.util.UUID;

import com.example.shopcore.catalog.dto.request.ProductRequest;
import com.example.shopcore.catalog.dto.response.AdminProductResponse;
import com.example.shopcore.catalog.dto.response.ProductResponse;
import com.example.shopcore.catalog.entity.Category;
import com.example.shopcore.catalog.entity.Product;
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
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<ProductResponse> listActiveProducts() {
        return productRepository.findAllByActiveTrueOrderByIdAsc().stream()
                .map(product -> buildProductResponse(product))
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getActiveProduct(UUID id) {
        return productRepository.findByIdAndActiveTrue(id)
                .map(product -> buildProductResponse(product))
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AdminProductResponse> listAdminProducts() {
        return productRepository.findAll(Sort.by("id")).stream()
                .map(product -> buildAdminProductResponse(product))
                .toList();
    }

    @Transactional(readOnly = true)
    public AdminProductResponse getAdminProduct(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        return buildAdminProductResponse(product);
    }

    @Transactional
    public Product createAdminProduct(ProductRequest request) {
        Category category = lockActiveCategory(request.getCategoryId());
        Product product = new Product();
        product.setName(request.getName());
        product.setCategoryId(category.getId());
        product.setName(request.getName().trim());
        product.setDescription(request.getDescription());
        product.setPriceVnd(request.getPriceVnd());

        Product savedProduct = productRepository.save(product);
        return savedProduct;
    }

    @Transactional
    public Product updateAdminProduct(UUID id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        if (!product.getSku().equals(request.getSku().trim())) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }
        Category category = lockActiveCategory(request.getCategoryId());
        product.setCategoryId(category.getId());
        product.setName(request.getName().trim());
        product.setDescription(request.getDescription());
        product.setPriceVnd(request.getPriceVnd());

        Product savedProduct = productRepository.save(product);
        return savedProduct;
    }

    @Transactional
    public void deactivateAdminProduct(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        product.setActive(false);
    }



    private Category lockActiveCategory(UUID categoryId) {
        return categoryRepository.findCategoryForUpdate(categoryId)
                .filter(Category::isActive)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
    }

    private ProductResponse buildProductResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .description(product.getDescription())
                .categoryId(product.getCategoryId())
                .priceVnd(product.getPriceVnd())
                .stock(product.getStock())
                .build();
    }

    public AdminProductResponse buildAdminProductResponse(Product product) {
        return AdminProductResponse.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .description(product.getDescription())
                .categoryId(product.getCategoryId())
                .priceVnd(product.getPriceVnd())
                .stock(product.getStock())
                .active(product.isActive())
                .version(product.getVersion())
                .build();
    }
}
