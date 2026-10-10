package com.stylehub.repository;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.stylehub.entity.Product;
import com.stylehub.enums.ProductGender;
import com.stylehub.enums.ProductStatus;


@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySlug(String slug);

    boolean existsBySlug(String slug);

    boolean existsByName(String name);

    // ── Customer: only ACTIVE products ───────────────────────────────────────

    Page<Product> findByStatus(ProductStatus status, Pageable pageable);

    Page<Product> findByCategoryIdAndStatus(Long categoryId, ProductStatus status, Pageable pageable);

    Page<Product> findByGenderAndStatus(ProductGender gender, ProductStatus status, Pageable pageable);

    // ── Search: name or brand contains keyword (case-insensitive) ────────────
    @Query("""
            SELECT p FROM Product p
            WHERE p.status = :status
            AND (LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
              OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :keyword, '%'))
              OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Product> searchByKeyword(
            @Param("keyword") String keyword,
            @Param("status") ProductStatus status,
            Pageable pageable);

    // ── Filter: category + gender + price range ───────────────────────────────
    @Query("""
            SELECT p FROM Product p
            WHERE p.status = :status
            AND (:categoryId IS NULL OR p.category.id = :categoryId)
            AND (:gender IS NULL OR p.gender = :gender)
            AND (:minPrice IS NULL OR p.sellingPrice >= :minPrice)
            AND (:maxPrice IS NULL OR p.sellingPrice <= :maxPrice)
            AND (:brand IS NULL OR LOWER(p.brand) = LOWER(:brand))
            """)
    Page<Product> filterProducts(
            @Param("status") ProductStatus status,
            @Param("categoryId") Long categoryId,
            @Param("gender") ProductGender gender,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("brand") String brand,
            Pageable pageable);

    // ── Admin: all products regardless of status ──────────────────────────────
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    boolean existsByCategoryId(Long categoryId);

}
