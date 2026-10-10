package com.stylehub.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

import com.stylehub.dto.ProductRequest;
import com.stylehub.dto.ProductResponse;
import com.stylehub.dto.ProductVariantRequest;
import com.stylehub.dto.ProductVariantResponse;
import com.stylehub.service.ProductService;

import lombok.RequiredArgsConstructor;


/**
 * Admin-only product endpoints.
 * Access controlled by SecurityConfig: /api/admin/** requires ROLE_ADMIN.
 */
@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;


    /**
     * POST /api/admin/products
     * Create a new product with images and variants in one request.
     */
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @RequestBody ProductRequest request) {

        return new ResponseEntity<>(productService.createProduct(request), HttpStatus.CREATED);
    }


    /**
     * GET /api/admin/products
     * All products (any status) with pagination.
     */
    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getAllProducts(
            @RequestParam(defaultValue = "0")   int page,
            @RequestParam(defaultValue = "12")  int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(productService.getAllProductsForAdmin(pageable));
    }


    /**
     * GET /api/admin/products/{productId}
     * Get any product by ID (including INACTIVE).
     */
    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable Long productId) {

        return ResponseEntity.ok(productService.getProductByIdForAdmin(productId));
    }


    /**
     * PUT /api/admin/products/{productId}
     * Update product details (only send fields you want to change).
     * Does NOT update images/variants — use variant endpoints for that.
     */
    @PutMapping("/{productId}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long productId,
            @RequestBody ProductRequest request) {

        return ResponseEntity.ok(productService.updateProduct(productId, request));
    }


    /**
     * DELETE /api/admin/products/{productId}
     * Permanently deletes a product and all its images and variants.
     */
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long productId) {

        productService.deleteProduct(productId);
        return ResponseEntity.noContent().build();
    }


    // ── Variant Management ────────────────────────────────────────────────────

    /**
     * POST /api/admin/products/{productId}/variants
     * Add a new size/color variant with stock.
     */
    @PostMapping("/{productId}/variants")
    public ResponseEntity<ProductVariantResponse> addVariant(
            @PathVariable Long productId,
            @RequestBody ProductVariantRequest request) {

        return new ResponseEntity<>(
                productService.addVariant(productId, request), HttpStatus.CREATED);
    }


    /**
     * PUT /api/admin/products/{productId}/variants/{variantId}
     * Update a variant's size, color, or stock quantity.
     */
    @PutMapping("/{productId}/variants/{variantId}")
    public ResponseEntity<ProductVariantResponse> updateVariant(
            @PathVariable Long productId,
            @PathVariable Long variantId,
            @RequestBody ProductVariantRequest request) {

        return ResponseEntity.ok(
                productService.updateVariant(productId, variantId, request));
    }


    /**
     * DELETE /api/admin/products/{productId}/variants/{variantId}
     * Delete a variant. Product total stock auto-updates.
     */
    @DeleteMapping("/{productId}/variants/{variantId}")
    public ResponseEntity<Void> deleteVariant(
            @PathVariable Long productId,
            @PathVariable Long variantId) {

        productService.deleteVariant(productId, variantId);
        return ResponseEntity.noContent().build();
    }

}
