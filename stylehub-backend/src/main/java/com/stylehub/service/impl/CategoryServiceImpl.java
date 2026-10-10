package com.stylehub.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stylehub.dto.CategoryRequest;
import com.stylehub.dto.CategoryResponse;
import com.stylehub.entity.Category;
import com.stylehub.exception.BadRequestException;
import com.stylehub.exception.CategoryAlreadyExistsException;
import com.stylehub.exception.ResourceNotFoundException;
import com.stylehub.repository.CategoryRepository;
import com.stylehub.service.CategoryService;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;


    // ── Admin: Create ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {

        validateName(request.getName(), null);
        validateSlug(request.getSlug(), null);

        Category parent = resolveParent(request.getParentCategoryId());

        Category category = Category.builder()
                .name(request.getName().trim())
                .description(request.getDescription())
                .slug(request.getSlug().toLowerCase().trim())
                .imageUrl(request.getImageUrl())
                .parentCategory(parent)
                .active(true)
                .build();

        return mapToResponse(categoryRepository.save(category));
    }


    // ── Admin: Update ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long categoryId, CategoryRequest request) {

        Category category = findByIdOrThrow(categoryId);

        if (request.getName() != null) {
            validateName(request.getName(), categoryId);
            category.setName(request.getName().trim());
        }

        if (request.getSlug() != null) {
            validateSlug(request.getSlug(), categoryId);
            category.setSlug(request.getSlug().toLowerCase().trim());
        }

        if (request.getDescription() != null) category.setDescription(request.getDescription());
        if (request.getImageUrl() != null)    category.setImageUrl(request.getImageUrl());

        if (request.getParentCategoryId() != null) {
            // Prevent circular reference: category cannot be its own parent
            if (request.getParentCategoryId().equals(categoryId)) {
                throw new BadRequestException("A category cannot be its own parent");
            }
            category.setParentCategory(resolveParent(request.getParentCategoryId()));
        }

        return mapToResponse(categoryRepository.save(category));
    }


    // ── Admin: Delete ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void deleteCategory(Long categoryId) {

        Category category = findByIdOrThrow(categoryId);

        // Cannot delete if it has sub-categories
        if (categoryRepository.existsByParentCategoryId(categoryId)) {
            throw new BadRequestException(
                    "Cannot delete category '" + category.getName()
                    + "' because it has sub-categories. Delete sub-categories first.");
        }

        categoryRepository.delete(category);
    }


    // ── Admin: Toggle active/inactive ─────────────────────────────────────────

    @Override
    @Transactional
    public CategoryResponse toggleActive(Long categoryId) {

        Category category = findByIdOrThrow(categoryId);
        category.setActive(!category.getActive());
        return mapToResponse(categoryRepository.save(category));
    }


    // ── Public: Top-level categories (Men, Women, Kids) ───────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllTopLevelCategories() {

        return categoryRepository.findByParentCategoryIsNullAndActiveTrue()
                .stream()
                .map(this::mapToResponseWithSubCategories)
                .toList();
    }


    // ── Public: Sub-categories of a given parent ──────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getSubCategories(Long parentId) {

        findByIdOrThrow(parentId); // validate parent exists
        return categoryRepository.findByParentCategoryIdAndActiveTrue(parentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // ── Public: Category by ID ────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long categoryId) {

        return mapToResponseWithSubCategories(findByIdOrThrow(categoryId));
    }


    // ── Public: Category by slug ──────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryBySlug(String slug) {

        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with slug: " + slug));

        return mapToResponseWithSubCategories(category);
    }


    // ── Public: All active categories (flat list) ─────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllActiveCategories() {

        return categoryRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    // ── Private helpers ───────────────────────────────────────────────────────

    private Category findByIdOrThrow(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id: " + id));
    }

    private Category resolveParent(Long parentId) {

        if (parentId == null) return null;
        return findByIdOrThrow(parentId);
    }

    private void validateName(String name, Long excludeId) {

        categoryRepository.findByName(name.trim()).ifPresent(existing -> {
            if (!existing.getId().equals(excludeId)) {
                throw new CategoryAlreadyExistsException(
                        "Category with name '" + name + "' already exists");
            }
        });
    }

    private void validateSlug(String slug, Long excludeId) {

        categoryRepository.findBySlug(slug.toLowerCase().trim()).ifPresent(existing -> {
            if (!existing.getId().equals(excludeId)) {
                throw new CategoryAlreadyExistsException(
                        "Category with slug '" + slug + "' already exists");
            }
        });
    }

    // Full response — includes sub-categories list
    private CategoryResponse mapToResponseWithSubCategories(Category category) {

        List<CategoryResponse> subs = category.getSubCategories() == null
                ? List.of()
                : category.getSubCategories().stream()
                        .filter(c -> Boolean.TRUE.equals(c.getActive()))
                        .map(this::mapToResponse)
                        .toList();

        return CategoryResponse.builder()
                .categoryId(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .slug(category.getSlug())
                .imageUrl(category.getImageUrl())
                .active(category.getActive())
                .parentCategoryId(category.getParentCategory() != null
                        ? category.getParentCategory().getId() : null)
                .parentCategoryName(category.getParentCategory() != null
                        ? category.getParentCategory().getName() : null)
                .subCategories(subs)
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }

    // Flat response — no sub-categories list (prevents deep nesting)
    private CategoryResponse mapToResponse(Category category) {

        return CategoryResponse.builder()
                .categoryId(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .slug(category.getSlug())
                .imageUrl(category.getImageUrl())
                .active(category.getActive())
                .parentCategoryId(category.getParentCategory() != null
                        ? category.getParentCategory().getId() : null)
                .parentCategoryName(category.getParentCategory() != null
                        ? category.getParentCategory().getName() : null)
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }

}
