package com.shoploc.shoploccatalogservice.service;

import com.shoploc.shoploccatalogservice.dto.PublicCategoryResponse;
import com.shoploc.shoploccatalogservice.dto.PublicProductResponse;
import com.shoploc.shoploccatalogservice.entity.Category;
import com.shoploc.shoploccatalogservice.entity.Commerce;
import com.shoploc.shoploccatalogservice.entity.Product;
import com.shoploc.shoploccatalogservice.repository.CategoryRepository;
import com.shoploc.shoploccatalogservice.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoryServiceTest {

    private CategoryRepository categoryRepository;
    private ProductRepository productRepository;
    private CategoryService service;

    @BeforeEach
    void setUp() {
        categoryRepository = mock(CategoryRepository.class);
        productRepository = mock(ProductRepository.class);
        service = new CategoryService(categoryRepository, productRepository);
    }

    private static Product productIn(Category category) {
        return Product.builder().category(category).build();
    }

    @Test
    void getAllCategoriesShouldReturnAllCategoriesSortedByLabel() {
        when(categoryRepository.findAll(Sort.by("label"))).thenReturn(List.of(
                Category.builder().id(2L).label("Boulangerie").build(),
                Category.builder().id(1L).label("Fromagerie").build()));

        List<PublicCategoryResponse> result = service.getAllCategories();

        assertEquals(2, result.size());
        assertEquals(new PublicCategoryResponse(2L, "Boulangerie"), result.get(0));
        assertEquals(new PublicCategoryResponse(1L, "Fromagerie"), result.get(1));
    }

    @Test
    void getAllCategoriesShouldReturnEmptyListWhenNoCategory() {
        when(categoryRepository.findAll(Sort.by("label"))).thenReturn(List.of());

        assertTrue(service.getAllCategories().isEmpty());
    }

    @Test
    void getCategoriesByCommerceShouldReturnDistinctCategoriesSortedByLabel() {
        var fromagerie = Category.builder().id(1L).label("Fromagerie").build();
        var boulangerie = Category.builder().id(2L).label("Boulangerie").build();
        when(productRepository.findByCommerce_IdAndActiveTrue(10L)).thenReturn(List.of(
                productIn(fromagerie), productIn(boulangerie), productIn(fromagerie)));

        List<PublicCategoryResponse> result = service.getCategoriesByCommerce(10L);

        assertEquals(List.of(
                new PublicCategoryResponse(2L, "Boulangerie"),
                new PublicCategoryResponse(1L, "Fromagerie")), result);
    }

    @Test
    void getCategoriesByCommerceShouldThrow404WhenNoCategoryFound() {
        when(productRepository.findByCommerce_IdAndActiveTrue(10L)).thenReturn(List.of());

        var ex = assertThrows(ResponseStatusException.class, () -> service.getCategoriesByCommerce(10L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void getProductsByCategoryShouldReturnActiveProductsPage() {
        Pageable pageable = PageRequest.of(0, 12);
        var category = Category.builder().id(1L).label("Boulangerie").build();
        var commerce = Commerce.builder().id(10L).build();
        var product = Product.builder().id(5L).name("Pain").description("Pain au levain")
                .price(BigDecimal.ONE).stock(3).active(true).commerce(commerce).category(category).build();
        when(categoryRepository.existsById(1L)).thenReturn(true);
        when(productRepository.findByCategory_IdAndActiveTrue(1L, pageable))
                .thenReturn(new PageImpl<>(List.of(product), pageable, 1));

        Page<PublicProductResponse> result = service.getProductsByCategory(1L, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Pain", result.getContent().get(0).name());
    }

    @Test
    void getProductsByCategoryShouldThrow404WhenCategoryUnknown() {
        when(categoryRepository.existsById(99L)).thenReturn(false);

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.getProductsByCategory(99L, PageRequest.of(0, 12)));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verifyNoInteractions(productRepository);
    }
}