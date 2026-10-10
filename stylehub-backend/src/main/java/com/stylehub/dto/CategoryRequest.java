package com.stylehub.dto;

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
public class CategoryRequest {

    private String name;

    private String description;

    private String slug;

    private String imageUrl;

    // null = top-level category, set value = sub-category
    private Long parentCategoryId;

}
