package com.stylehub.dto;

import java.math.BigDecimal;
import java.util.List;

import com.stylehub.enums.ProductGender;
import com.stylehub.enums.ProductStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequest {

    private String name;

    private String description;

    private String brand;

    private BigDecimal price;

    // Optional — defaults to 0 if not provided
    private BigDecimal discountPercent;

    private String material;

    private ProductGender gender;

    private ProductStatus status;

    private String slug;

    private Long categoryId;

    // Images to attach when creating/updating
    private List<ProductImageRequest> images;

    // Variants (size + color + stock)
    private List<ProductVariantRequest> variants;

}
