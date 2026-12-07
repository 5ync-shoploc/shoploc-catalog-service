package com.shoploc.shoploccatalogservice.service;

import com.shoploc.shoploccatalogservice.dto.PublicCommerceResponse;
import com.shoploc.shoploccatalogservice.entity.Commerce;
import com.shoploc.shoploccatalogservice.repository.CommerceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommerceServiceTest {

    private CommerceRepository repository;
    private CommerceService service;

    @BeforeEach
    void setUp() {
        repository = mock(CommerceRepository.class);
        service = new CommerceService(repository);
    }

    @Test
    void getMyCommercesShouldReturnOnlyMerchantCommerces() {
        Commerce commerce = Commerce.builder().id(1L).name("Le Pain Doré").address("12 rue du Marché").idCommercant("user-1").build();
        when(repository.findByIdCommercant("user-1")).thenReturn(List.of(commerce));

        List<PublicCommerceResponse> result = service.getMyCommerces("user-1");

        assertEquals(1, result.size());
        assertEquals("Le Pain Doré", result.get(0).name());
    }

    @Test
    void getMyCommercesShouldReturnEmptyListWhenNone() {
        when(repository.findByIdCommercant("user-2")).thenReturn(List.of());

        assertTrue(service.getMyCommerces("user-2").isEmpty());
    }
}
