package com.shoploc.shoploccatalogservice.controller;

import com.shoploc.shoploccatalogservice.dto.*;
import com.shoploc.shoploccatalogservice.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products/categories")
@Tag(name = "Produits", description = "Catalogue public, gestion par le commerçant, et endpoints internes à order-service.")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @Operation(summary = "Voir les détails d'une catégorie", description = "Accès public. Utilisée principalement pour récupérer le nom d'une catégorie")
    @GetMapping("/{id}")
    public PublicCategoryResponse getCategoryDetails(@PathVariable Long id) {
        return service.getPublicCategory(id);
    }

    @Operation(summary = "Lister toutes les catégories", description = "Accès public. Toutes catégories confondues, triées par libellé.")
    @GetMapping
    public List<PublicCategoryResponse> getAllCategories() {
        return service.getAllCategories();
    }

    @Operation(summary = "Lister les catégories d'un commerce",
            description = "Accès public. Catégories des produits actifs du commerce, sans doublon, triées par libellé.")
    @ApiResponse(responseCode = "200", description = "Catégories du commerce")
    @ApiResponse(responseCode = "404", description = "Commerce introuvable ou sans catégories (sans produits)")
    @GetMapping("/commerce/{commerceId}")
    public List<PublicCategoryResponse> getCategoriesByCommerce(@PathVariable Long commerceId) {
        return service.getCategoriesByCommerce(commerceId);
    }

    @Operation(summary = "Lister les articles d'une catégorie", description = "Accès public. Seuls les articles actifs sont listés.")
    @ApiResponse(responseCode = "200", description = "Articles de la catégorie (page vide si aucun)")
    @ApiResponse(responseCode = "404", description = "Catégorie introuvable")
    @GetMapping("/{categoryId}/products")
    public Page<PublicProductResponse> getProductsByCategory(@PathVariable Long categoryId, Pageable pageable) {
        return service.getProductsByCategory(categoryId, pageable);
    }
}