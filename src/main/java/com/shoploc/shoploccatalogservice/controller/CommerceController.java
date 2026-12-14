package com.shoploc.shoploccatalogservice.controller;

import com.shoploc.shoploccatalogservice.dto.CreateCommerceRequest;
import com.shoploc.shoploccatalogservice.dto.PublicCommerceResponse;
import com.shoploc.shoploccatalogservice.service.CommerceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/commerces")
@Tag(name = "Commerces", description = "Gestion par le commerçant.")
public class CommerceController {

    private static final String ROLE_COMMERCANT = "COMMERCANT";

    private final CommerceService service;

    public CommerceController(CommerceService service) {
        this.service = service;
    }

    @Operation(summary = "Mes commerces", description = "Réservé au commerçant connecté.")
    @ApiResponse(responseCode = "200", description = "Mes commerces")
    @ApiResponse(responseCode = "401", description = "En-têtes X-User-Id / X-User-Role manquants")
    @ApiResponse(responseCode = "403", description = "Rôle différent de COMMERCANT")
    @GetMapping("/my")
    public List<PublicCommerceResponse> getMyCommerces(
            @Parameter(description = "Identifiant de l'utilisateur connecté (en-tête de confiance posé par la Gateway)")
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Parameter(description = "Rôle de l'utilisateur connecté", example = "COMMERCANT")
            @RequestHeader(value = "X-User-Role", required = false) String userRole
    ) {
        requireCommercant(userId, userRole);
        return service.getMyCommerces(userId);
    }

    @Operation(summary = "[Interne] Créer un commerce", description = "Appelé par governance-service une fois une demande de validation acceptée.")
    @ApiResponse(responseCode = "201", description = "Commerce créé")
    @PostMapping("/internal")
    public ResponseEntity<PublicCommerceResponse> createCommerce(@Valid @RequestBody CreateCommerceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createCommerce(request));
    }

    private void requireCommercant(String userId, String userRole) {
        if (userId == null || userId.isBlank() || userRole == null || userRole.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentification requise");
        }
        if (!ROLE_COMMERCANT.equalsIgnoreCase(userRole)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Seul le commerçant peut consulter ses commerces");
        }
    }
}
