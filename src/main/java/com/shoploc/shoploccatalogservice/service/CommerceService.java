package com.shoploc.shoploccatalogservice.service;

import com.shoploc.shoploccatalogservice.dto.CreateCommerceRequest;
import com.shoploc.shoploccatalogservice.dto.PublicCommerceResponse;
import com.shoploc.shoploccatalogservice.entity.Commerce;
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

    public PublicCommerceResponse createCommerce(CreateCommerceRequest request) {
        Commerce commerce = Commerce.builder()
                .name(request.name())
                .address(request.address())
                .phone(request.phone())
                .idCommercant(request.idCommercant())
                .active(true)
                .build();
        return PublicCommerceResponse.fromEntity(repository.save(commerce));
    }
}
