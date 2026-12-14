package com.shoploc.shoploccatalogservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record CreateCommerceRequest(
        @Schema(example = "Le Pain Doré") @NotBlank(message = "Le nom du commerce est obligatoire") String name,
        @Schema(example = "12 rue du Marché") @NotBlank(message = "L'adresse est obligatoire") String address,
        @Schema(example = "0601020304", nullable = true) String phone,
        @Schema(description = "Identifiant du commerçant propriétaire", example = "a1b2c3d4-...")
        @NotBlank(message = "L'identifiant du commerçant est obligatoire") String idCommercant
) {}
