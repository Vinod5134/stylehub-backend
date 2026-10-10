package com.stylehub.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryResponse {

    private Long categoryId;

    private String name;

    private String description;

    private String slug;

    private String imageUrl;

    private Boolean active;

    // Flat parent info (just id + name, no deep nesting)
    private Long parentCategoryId;

    private String parentCategoryName;

    // Sub-categories (only populated on GET by id / GET top-level with children)
    private List<CategoryResponse> subCategories;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
