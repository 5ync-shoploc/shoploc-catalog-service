package com.shoploc.shoploccatalogservice.dto;

import com.shoploc.shoploccatalogservice.entity.Commerce;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Vue d'un commerce pour son commerçant")
public record PublicCommerceResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Le Pain Doré") String name,
        @Schema(example = "12 rue du Marché") String address) {
    public static PublicCommerceResponse fromEntity(Commerce c) {
        return new PublicCommerceResponse(c.getId(), c.getName(), c.getAddress());
    }
}
