package com.stylehub.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stylehub.dto.CategoryRequest;
import com.stylehub.dto.CategoryResponse;
import com.stylehub.service.CategoryService;

import lombok.RequiredArgsConstructor;


/**
 * Admin-only category endpoints.
 * Access controlled by SecurityConfig: /api/admin/** requires ROLE_ADMIN.
 */
@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;


    /**
     * POST /api/admin/categories
     * Creates a new category (top-level or sub-category).
     *
     * Body:
     * {
     *   "name": "Men",
     *   "description": "Clothing for men",
     *   "slug": "men",
     *   "imageUrl": "https://...",
     *   "parentCategoryId": null        <- null = top-level
     * }
     *
     * Sub-category example:
     * {
     *   "name": "Shirts",
     *   "slug": "mens-shirts",
     *   "parentCategoryId": 1           <- ID of "Men"
     * }
     */
    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(
            @RequestBody CategoryRequest request) {

        return new ResponseEntity<>(
                categoryService.createCategory(request),
                HttpStatus.CREATED);
    }


    /**
     * PUT /api/admin/categories/{categoryId}
     * Updates an existing category. Only send the fields you want to change.
     */
    @PutMapping("/{categoryId}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long categoryId,
            @RequestBody CategoryRequest request) {

        return ResponseEntity.ok(
                categoryService.updateCategory(categoryId, request));
    }


    /**
     * DELETE /api/admin/categories/{categoryId}
     * Deletes a category. Fails if it still has sub-categories.
     */
    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Long categoryId) {

        categoryService.deleteCategory(categoryId);
        return ResponseEntity.noContent().build();
    }


    /**
     * PATCH /api/admin/categories/{categoryId}/toggle-active
     * Toggles a category between active and inactive.
     * Inactive categories are hidden from customers.
     */
    @PatchMapping("/{categoryId}/toggle-active")
    public ResponseEntity<CategoryResponse> toggleActive(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(
                categoryService.toggleActive(categoryId));
    }


    /**
     * GET /api/admin/categories
     * Returns ALL categories (including inactive) for admin view.
     */
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {

        return ResponseEntity.ok(
                categoryService.getAllTopLevelCategories());
    }


    /**
     * GET /api/admin/categories/{categoryId}
     * Returns a single category by ID with sub-categories.
     */
    @GetMapping("/{categoryId}")
    public ResponseEntity<CategoryResponse> getCategoryById(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(
                categoryService.getCategoryById(categoryId));
    }

}
