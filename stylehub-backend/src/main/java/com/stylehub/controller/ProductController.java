package com.stylehub.controller;

import java.math.BigDecimal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.stylehub.dto.ProductResponse;
import com.stylehub.enums.ProductGender;
import com.stylehub.service.ProductService;

import lombok.RequiredArgsConstructor;


/**
 * Public product endpoints — no authentication required.
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;


    /**
     * GET /api/products
     * All active products with pagination and sorting.
     *
     * Params: page (0-based), size, sortBy (name/price/sellingPrice/createdAt), sortDir (asc/desc)
     */
    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getAllProducts(
            @RequestParam(defaultValue = "0")   int page,
            @RequestParam(defaultValue = "12")  int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        return ResponseEntity.ok(productService.getAllActiveProducts(pageable));
    }


    /**
     * GET /api/products/{productId}
     * Get a single active product by ID.
     */
    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable Long productId) {

        return ResponseEntity.ok(productService.getProductById(productId));
    }


    /**
     * GET /api/products/slug/{slug}
     * Get a product by its URL slug (SEO-friendly).
     * e.g. /api/products/slug/mens-blue-oxford-shirt
     */
    @GetMapping("/slug/{slug}")
    public ResponseEntity<ProductResponse> getProductBySlug(
            @PathVariable String slug) {

        return ResponseEntity.ok(productService.getProductBySlug(slug));
    }


    /**
     * GET /api/products/category/{categoryId}
     * All active products under a specific category.
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<ProductResponse>> getProductsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0")   int page,
            @RequestParam(defaultValue = "12")  int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        return ResponseEntity.ok(productService.getProductsByCategory(categoryId, pageable));
    }


    /**
     * GET /api/products/search?keyword=shirt
     * Full-text search across name, brand, description.
     */
    @GetMapping("/search")
    public ResponseEntity<Page<ProductResponse>> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0")   int page,
            @RequestParam(defaultValue = "12")  int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        return ResponseEntity.ok(productService.searchProducts(keyword, pageable));
    }


    /**
     * GET /api/products/filter
     * Filter products by category, gender, price range, brand.
     *
     * All params are optional — combine any filters you need.
     * e.g. /api/products/filter?categoryId=1&gender=MEN&minPrice=500&maxPrice=2000&sortBy=sellingPrice&sortDir=asc
     */
    @GetMapping("/filter")
    public ResponseEntity<Page<ProductResponse>> filterProducts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) ProductGender gender,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String brand,
            @RequestParam(defaultValue = "0")   int page,
            @RequestParam(defaultValue = "12")  int size,
            @RequestParam(defaultValue = "sellingPrice") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        return ResponseEntity.ok(
                productService.filterProducts(categoryId, gender, minPrice, maxPrice, brand, pageable));
    }


    // ── Helper ────────────────────────────────────────────────────────────────

    private Pageable buildPageable(int page, int size, String sortBy, String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        return PageRequest.of(page, size, sort);
    }

}
