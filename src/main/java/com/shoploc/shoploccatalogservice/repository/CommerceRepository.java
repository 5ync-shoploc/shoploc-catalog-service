package com.shoploc.shoploccatalogservice.repository;

import com.shoploc.shoploccatalogservice.entity.Commerce;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommerceRepository extends JpaRepository<Commerce, Long> {
    List<Commerce> findByIdCommercant(String idCommercant);
}