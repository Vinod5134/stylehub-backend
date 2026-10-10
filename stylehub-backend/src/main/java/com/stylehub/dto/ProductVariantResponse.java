package com.stylehub.dto;

import com.stylehub.enums.SizeType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductVariantResponse {

    private Long variantId;

    private SizeType size;

    private String color;

    private Integer stockQuantity;

}
