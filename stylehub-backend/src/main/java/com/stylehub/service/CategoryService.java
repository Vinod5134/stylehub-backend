package com.stylehub.service;

import java.util.List;

import com.stylehub.dto.CategoryRequest;
import com.stylehub.dto.CategoryResponse;


public interface CategoryService {

    // ── Admin operations ──────────────────────────────────────────────────────

    CategoryResponse createCategory(CategoryRequest request);

    CategoryResponse updateCategory(Long categoryId, CategoryRequest request);

    void deleteCategory(Long categoryId);

    CategoryResponse toggleActive(Long categoryId);

    // ── Customer / public operations ──────────────────────────────────────────

    List<CategoryResponse> getAllTopLevelCategories();

    List<CategoryResponse> getSubCategories(Long parentId);

    CategoryResponse getCategoryById(Long categoryId);

    CategoryResponse getCategoryBySlug(String slug);

    List<CategoryResponse> getAllActiveCategories();

}
