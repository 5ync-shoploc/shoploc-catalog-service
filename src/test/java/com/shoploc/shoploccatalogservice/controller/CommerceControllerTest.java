package com.shoploc.shoploccatalogservice.controller;

import com.shoploc.shoploccatalogservice.dto.CreateCommerceRequest;
import com.shoploc.shoploccatalogservice.dto.PublicCommerceResponse;
import com.shoploc.shoploccatalogservice.service.CommerceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommerceControllerTest {

    private CommerceService service;
    private CommerceController controller;

    @BeforeEach
    void setUp() {
        service = mock(CommerceService.class);
        controller = new CommerceController(service);
    }

    @Test
    void getMyCommercesShouldDelegateToService() {
        var expected = List.of(new PublicCommerceResponse(1L, "Le Pain Doré", "12 rue du Marché"));
        when(service.getMyCommerces("user-1")).thenReturn(expected);

        assertEquals(expected, controller.getMyCommerces("user-1", "COMMERCANT"));
    }

    @Test
    void getMyCommercesShouldRejectMissingHeaders() {
        var ex = assertThrows(ResponseStatusException.class, () -> controller.getMyCommerces(null, null));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    void getMyCommercesShouldRejectNonMerchantRole() {
        var ex = assertThrows(ResponseStatusException.class, () -> controller.getMyCommerces("user-1", "CLIENT"));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void createCommerceShouldDelegateToServiceAndReturn201() {
        var request = new CreateCommerceRequest("Le Pain Doré", "12 rue du Marché", "0601020304", "user-1");
        var expected = new PublicCommerceResponse(1L, "Le Pain Doré", "12 rue du Marché");
        when(service.createCommerce(request)).thenReturn(expected);

        ResponseEntity<PublicCommerceResponse> response = controller.createCommerce(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(expected, response.getBody());
    }
}
