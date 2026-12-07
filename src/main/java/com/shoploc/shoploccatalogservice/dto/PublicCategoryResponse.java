package com.shoploc.shoploccatalogservice.dto;

import com.shoploc.shoploccatalogservice.entity.Category;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Vue publique d'une catégorie identifiée par son id")
public record PublicCategoryResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Pain au levain") String label) {
    public static PublicCategoryResponse fromEntity(Category c) {
        return new PublicCategoryResponse(
                c.getId(),
                c.getLabel());
    }
}
