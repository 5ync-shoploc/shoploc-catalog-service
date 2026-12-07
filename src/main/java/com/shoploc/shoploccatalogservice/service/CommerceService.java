package com.shoploc.shoploccatalogservice.service;

import com.shoploc.shoploccatalogservice.dto.PublicCommerceResponse;
import com.shoploc.shoploccatalogservice.repository.CommerceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommerceService {

    private final CommerceRepository repository;

    public CommerceService(CommerceRepository repository) {
        this.repository = repository;
    }

    public List<PublicCommerceResponse> getMyCommerces(String merchantId) {
        return repository.findByIdCommercant(merchantId).stream()
                .map(PublicCommerceResponse::fromEntity)
                .toList();
    }
}
