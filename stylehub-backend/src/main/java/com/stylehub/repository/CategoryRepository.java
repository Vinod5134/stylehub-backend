package com.stylehub.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.stylehub.entity.Category;


@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Top-level categories (no parent)
    List<Category> findByParentCategoryIsNullAndActiveTrue();

    // Sub-categories of a given parent
    List<Category> findByParentCategoryIdAndActiveTrue(Long parentId);

    // All active categories (for customer list)
    List<Category> findByActiveTrue();

    Optional<Category> findBySlug(String slug);

    Optional<Category> findByName(String name);

    boolean existsByName(String name);

    boolean existsBySlug(String slug);

    // Count products under a category (used before delete — will extend for Product)
    boolean existsByParentCategoryId(Long parentId);

}
