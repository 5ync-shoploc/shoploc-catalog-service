package com.shoploc.shoploccatalogservice.controller;

import com.shoploc.shoploccatalogservice.dto.PublicCategoryResponse;
import com.shoploc.shoploccatalogservice.dto.PublicProductResponse;
import com.shoploc.shoploccatalogservice.service.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoryControllerTest {

    private CategoryService service;
    private CategoryController controller;

    @BeforeEach
    void setUp() {
        service = mock(CategoryService.class);
        controller = new CategoryController(service);
    }

    @Test
    void getAllCategoriesShouldDelegateToService() {
        var expected = List.of(new PublicCategoryResponse(1L, "Boulangerie"));
        when(service.getAllCategories()).thenReturn(expected);

        assertEquals(expected, controller.getAllCategories());
    }

    @Test
    void getCategoriesByCommerceShouldDelegateToService() {
        var expected = List.of(new PublicCategoryResponse(1L, "Boulangerie"));
        when(service.getCategoriesByCommerce(10L)).thenReturn(expected);

        assertEquals(expected, controller.getCategoriesByCommerce(10L));
    }

    @Test
    void getCategoriesByCommerceShouldPropagate404() {
        when(service.getCategoriesByCommerce(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Commerce introuvable"));

        var ex = assertThrows(ResponseStatusException.class, () -> controller.getCategoriesByCommerce(99L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void getProductsByCategoryShouldDelegateToService() {
        Pageable pageable = PageRequest.of(0, 12);
        Page<PublicProductResponse> expected = new PageImpl<>(List.of(), pageable, 0);
        when(service.getProductsByCategory(1L, pageable)).thenReturn(expected);

        assertEquals(expected, controller.getProductsByCategory(1L, pageable));
    }
}