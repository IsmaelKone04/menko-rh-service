package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.port.in.FilialeUseCase;
import com.menko.rh.presentation.rest.dto.request.CreateFilialeRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateFilialeRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.FilialeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/admin/filiales")
@Tag(name = "Administration - Filiales", description = "Gestion des filiales du groupe")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class FilialeController {

    private final FilialeUseCase filialeUseCase;

    @PostMapping
    @Operation(summary = "Créer une filiale")
    public ResponseEntity<ApiResponse<FilialeResponse>> createFiliale(@Valid @RequestBody CreateFilialeRequest request) {
        var filiale = filialeUseCase.createFiliale(
                new FilialeUseCase.CreateFilialeCommand(request.code(), request.nom(), request.description()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Filiale créée", toResponse(filiale)));
    }

    @GetMapping
    @Operation(summary = "Lister toutes les filiales")
    public ResponseEntity<ApiResponse<List<FilialeResponse>>> listFiliales() {
        List<FilialeResponse> filiales = filialeUseCase.listAll().stream()
                .map(this::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(filiales));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une filiale par ID")
    public ResponseEntity<ApiResponse<FilialeResponse>> getFiliale(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(toResponse(filialeUseCase.getById(id))));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une filiale")
    public ResponseEntity<ApiResponse<FilialeResponse>> updateFiliale(@PathVariable UUID id,
                                                                       @Valid @RequestBody UpdateFilialeRequest request) {
        var filiale = filialeUseCase.updateFiliale(
                new FilialeUseCase.UpdateFilialeCommand(id, request.nom(), request.description()));
        return ResponseEntity.ok(ApiResponse.ok("Filiale mise à jour", toResponse(filiale)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Désactiver une filiale")
    public ResponseEntity<ApiResponse<Void>> deactivateFiliale(@PathVariable UUID id) {
        filialeUseCase.deactivate(id);
        return ResponseEntity.ok(ApiResponse.ok("Filiale désactivée"));
    }

    private FilialeResponse toResponse(com.menko.rh.domain.model.Filiale f) {
        return FilialeResponse.builder()
                .id(f.getId())
                .code(f.getCode())
                .nom(f.getNom())
                .description(f.getDescription())
                .active(f.isActive())
                .createdAt(f.getCreatedAt())
                .updatedAt(f.getUpdatedAt())
                .build();
    }
}
