package com.example.shopcore.catalog.service;

import java.util.List;
import java.util.UUID;

import com.example.shopcore.catalog.dto.request.CreateAdminProductRequest;
import com.example.shopcore.catalog.dto.request.UpdateAdminProductRequest;
import com.example.shopcore.catalog.dto.response.AdminProductResponse;
import com.example.shopcore.catalog.dto.response.ProductResponse;
import com.example.shopcore.catalog.entity.Category;
import com.example.shopcore.catalog.entity.Product;
import com.example.shopcore.catalog.repository.CategoryRepository;
import com.example.shopcore.catalog.repository.ProductRepository;
import com.example.shopcore.common.api.PageResponse;
import com.example.shopcore.common.exception.AppException;
import com.example.shopcore.common.exception.ErrorCode;
import com.example.shopcore.inventory.entity.StockAdjustment;
import com.example.shopcore.inventory.repository.StockAdjustmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final StockAdjustmentRepository stockAdjustmentRepository;

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> listActiveProducts(
            String name, int page, int size, String sort) {
        if (page < 0 || size < 1 || size > 100) {
            throw new AppException(ErrorCode.BAD_REQUEST);
        }

        if (sort == null) {
            sort = "name,asc";
        }

        Sort productSort = buildProductSort(sort);
        PageRequest pageRequest = PageRequest.of(page, size, productSort);

        if (name != null) {
            name = name.strip();
        } else {
            name = "";
        }

        Page<Product> products = productRepository.findByActiveTrueAndNameContainingIgnoreCase(name, pageRequest);
        List<ProductResponse> productResponses = products.stream()
                .map(product -> buildProductResponse(product))
                .toList();
        return PageResponse.<ProductResponse>builder()
                .page(products.getNumber())
                .size(products.getSize())
                .totalElements(products.getTotalElements())
                .totalPages(products.getTotalPages())
                .content(productResponses)
                .sort(sort)
                .build();
    }

    private Sort buildProductSort(String requestedSort) {
        Sort productSort = switch (requestedSort) {
            case "name,asc" -> Sort.by("name");
            case "priceVnd,asc" -> Sort.by("priceVnd");
            case "priceVnd,desc" -> Sort.by(Sort.Direction.DESC, "priceVnd");
            case "createdAt,desc" -> Sort.by(Sort.Direction.DESC, "createdAt");
            default -> throw new AppException(ErrorCode.BAD_REQUEST);
        };
        return productSort.and(Sort.by("id"));
    }

    @Transactional(readOnly = true)
    public ProductResponse getActiveProductDetail(UUID productId) {
        return productRepository.findByIdAndActiveTrue(productId)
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
    public AdminProductResponse getAdminProductDetail(UUID productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        return buildAdminProductResponse(product);
    }

    @Transactional
    public AdminProductResponse createAdminProduct(CreateAdminProductRequest request) {
        int initialStock = 0;
        if (request.getInitialStock() != null) {
            initialStock = request.getInitialStock();
        }

        UUID actorId = null;
        if (initialStock > 0) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            boolean admin = authentication != null && authentication.getAuthorities().stream()
                    .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
            if (!admin) {
                throw new AppException(ErrorCode.FORBIDDEN);
            }
            actorId = UUID.fromString(authentication.getName());
        }

        Category category = lockActiveCategory(request.getCategoryId());
        Product product = new Product(request.getSku().trim());
        product.setCategoryId(category.getId());
        product.setName(request.getName().trim());
        product.setDescription(request.getDescription());
        product.setPriceVnd(request.getPriceVnd());
        product.setStock(initialStock);

        Product savedProduct = productRepository.save(product);
        if (initialStock > 0) {
            StockAdjustment adjustment = StockAdjustment.builder()
                    .productId(savedProduct.getId())
                    .delta(initialStock)
                    .reason("Initial stock")
                    .actorId(actorId)
                    .build();
            stockAdjustmentRepository.save(adjustment);
        }
        return buildAdminProductResponse(savedProduct);
    }

    @Transactional
    public AdminProductResponse updateAdminProduct(UUID productId, UpdateAdminProductRequest request) {
        Product product = productRepository.findById(productId)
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
        productRepository.flush();
        return buildAdminProductResponse(savedProduct);
    }

    @Transactional
    public void deactivateAdminProduct(UUID productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        product.setActive(false);
        productRepository.save(product);
    }

    private Category lockActiveCategory(UUID categoryId) {
        return categoryRepository.findCategoryForUpdate(categoryId)
                .filter(category -> category.isActive())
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

    private AdminProductResponse buildAdminProductResponse(Product product) {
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
