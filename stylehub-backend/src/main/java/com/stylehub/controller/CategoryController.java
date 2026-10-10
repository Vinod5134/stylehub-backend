package com.stylehub.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.stylehub.dto.CategoryResponse;
import com.stylehub.service.CategoryService;

import lombok.RequiredArgsConstructor;


/**
 * Public category endpoints — no authentication required.
 * Customers browse categories through these endpoints.
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;


    /**
     * GET /api/categories
     * Returns all active top-level categories with their sub-categories.
     * e.g. Men → [Shirts, Jeans, Jackets], Women → [Dresses, Tops]
     */
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllTopLevelCategories() {

        return ResponseEntity.ok(categoryService.getAllTopLevelCategories());
    }


    /**
     * GET /api/categories/all
     * Returns a flat list of all active categories.
     * Useful for dropdowns in the frontend.
     */
    @GetMapping("/all")
    public ResponseEntity<List<CategoryResponse>> getAllActiveCategories() {

        return ResponseEntity.ok(categoryService.getAllActiveCategories());
    }


    /**
     * GET /api/categories/{categoryId}
     * Returns a single category by ID including its sub-categories.
     */
    @GetMapping("/{categoryId}")
    public ResponseEntity<CategoryResponse> getCategoryById(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(categoryService.getCategoryById(categoryId));
    }


    /**
     * GET /api/categories/{categoryId}/subcategories
     * Returns direct sub-categories of the given parent category.
     */
    @GetMapping("/{categoryId}/subcategories")
    public ResponseEntity<List<CategoryResponse>> getSubCategories(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(categoryService.getSubCategories(categoryId));
    }


    /**
     * GET /api/categories/slug/{slug}
     * Returns a category by its URL-friendly slug.
     * e.g. GET /api/categories/slug/mens-shirts
     */
    @GetMapping("/slug/{slug}")
    public ResponseEntity<CategoryResponse> getCategoryBySlug(
            @PathVariable String slug) {

        return ResponseEntity.ok(categoryService.getCategoryBySlug(slug));
    }

}
