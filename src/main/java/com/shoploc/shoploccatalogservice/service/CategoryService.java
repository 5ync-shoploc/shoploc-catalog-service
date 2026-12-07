package com.shoploc.shoploccatalogservice.service;

import com.shoploc.shoploccatalogservice.dto.*;
import com.shoploc.shoploccatalogservice.entity.Product;
import com.shoploc.shoploccatalogservice.repository.CategoryRepository;
import com.shoploc.shoploccatalogservice.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(
                           CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public PublicCategoryResponse getPublicCategory(Long categoryId ) {
        return categoryRepository.findById(categoryId)
                .map(PublicCategoryResponse::fromEntity)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Catégorie introuvable"));
    }

    public List<PublicCategoryResponse> getAllCategories() {
        return categoryRepository.findAll(Sort.by("label")).stream()
                .map(PublicCategoryResponse::fromEntity)
                .toList();
    }

    public List<PublicCategoryResponse> getCategoriesByCommerce(Long commerceId) {
        List<PublicCategoryResponse> categories = productRepository.findByCommerce_IdAndActiveTrue(commerceId).stream()
                .map(Product::getCategory)
                .map(PublicCategoryResponse::fromEntity)
                .distinct()
                .sorted(Comparator.comparing(PublicCategoryResponse::label, String.CASE_INSENSITIVE_ORDER))
                .toList();

        if (categories.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucune catégorie trouvée pour ce commerce");
        }

        return categories;
    }

    public Page<PublicProductResponse> getProductsByCategory(Long categoryId, Pageable pageable) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Catégorie introuvable");
        }
        return productRepository.findByCategory_IdAndActiveTrue(categoryId, pageable)
                .map(PublicProductResponse::fromEntity);
    }
}