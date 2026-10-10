package com.stylehub.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.stylehub.enums.ProductGender;
import com.stylehub.enums.ProductStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {

    private Long productId;

    private String name;

    private String description;

    private String brand;

    private BigDecimal price;

    private BigDecimal discountPercent;

    private BigDecimal sellingPrice;

    private String material;

    private ProductGender gender;

    private ProductStatus status;

    private String slug;

    private Integer totalStock;

    // Category info
    private Long categoryId;

    private String categoryName;

    // All images (sorted by displayOrder)
    private List<ProductImageResponse> images;

    // All variants
    private List<ProductVariantResponse> variants;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
