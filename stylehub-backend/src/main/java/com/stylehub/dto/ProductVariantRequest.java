package com.stylehub.dto;

import com.stylehub.enums.SizeType;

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
public class ProductVariantRequest {

    private SizeType size;

    private String color;

    private Integer stockQuantity;

}
