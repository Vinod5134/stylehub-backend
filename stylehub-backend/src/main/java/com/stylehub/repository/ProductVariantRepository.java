package com.stylehub.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.stylehub.entity.ProductVariant;
import com.stylehub.enums.SizeType;


@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {

    List<ProductVariant> findByProductId(Long productId);

    Optional<ProductVariant> findByIdAndProductId(Long variantId, Long productId);

    boolean existsByProductIdAndSizeAndColor(Long productId, SizeType size, String color);

    // Total stock across all variants for a product
    @Query("SELECT COALESCE(SUM(v.stockQuantity), 0) FROM ProductVariant v WHERE v.product.id = :productId")
    Integer sumStockByProductId(@Param("productId") Long productId);

}
