package com.shoploc.shoploccatalogservice.service;

import com.shoploc.shoploccatalogservice.dto.CreateCommerceRequest;
import com.shoploc.shoploccatalogservice.dto.PublicCommerceResponse;
import com.shoploc.shoploccatalogservice.entity.Commerce;
import com.shoploc.shoploccatalogservice.repository.CommerceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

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

    @Test
    void createCommerceShouldSaveActiveCommerceForMerchant() {
        var request = new CreateCommerceRequest("Le Pain Doré", "12 rue du Marché", "0601020304", "user-1");
        when(repository.save(any(Commerce.class))).thenAnswer(invocation -> {
            Commerce c = invocation.getArgument(0);
            c.setId(1L);
            return c;
        });

        PublicCommerceResponse result = service.createCommerce(request);

        ArgumentCaptor<Commerce> captor = ArgumentCaptor.forClass(Commerce.class);
        verify(repository).save(captor.capture());
        Commerce saved = captor.getValue();
        assertEquals("Le Pain Doré", saved.getName());
        assertEquals("12 rue du Marché", saved.getAddress());
        assertEquals("user-1", saved.getIdCommercant());
        assertTrue(saved.getActive());
        assertEquals(1L, result.id());
    }
}
