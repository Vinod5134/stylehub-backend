package com.stylehub.service;

import java.math.BigDecimal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.stylehub.dto.ProductRequest;
import com.stylehub.dto.ProductResponse;
import com.stylehub.dto.ProductVariantRequest;
import com.stylehub.dto.ProductVariantResponse;
import com.stylehub.enums.ProductGender;


public interface ProductService {

    // ── Admin operations ──────────────────────────────────────────────────────

    ProductResponse createProduct(ProductRequest request);

    ProductResponse updateProduct(Long productId, ProductRequest request);

    void deleteProduct(Long productId);

    ProductResponse getProductByIdForAdmin(Long productId);

    Page<ProductResponse> getAllProductsForAdmin(Pageable pageable);

    // Variant management
    ProductVariantResponse addVariant(Long productId, ProductVariantRequest request);

    ProductVariantResponse updateVariant(Long productId, Long variantId, ProductVariantRequest request);

    void deleteVariant(Long productId, Long variantId);

    // ── Customer / public operations ──────────────────────────────────────────

    Page<ProductResponse> getAllActiveProducts(Pageable pageable);

    ProductResponse getProductBySlug(String slug);

    ProductResponse getProductById(Long productId);

    Page<ProductResponse> getProductsByCategory(Long categoryId, Pageable pageable);

    Page<ProductResponse> searchProducts(String keyword, Pageable pageable);

    Page<ProductResponse> filterProducts(
            Long categoryId,
            ProductGender gender,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String brand,
            Pageable pageable);

}
