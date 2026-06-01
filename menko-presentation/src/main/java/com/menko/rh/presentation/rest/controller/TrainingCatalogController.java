package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.TrainingCatalog;
import com.menko.rh.domain.model.TrainingType;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.TrainingCatalogUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.CreateTrainingCatalogRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateTrainingCatalogRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.PageResponse;
import com.menko.rh.presentation.rest.dto.response.TrainingCatalogResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/filiales/{filialeId}/training-catalog")
@Tag(name = "Catalogue formations", description = "Gestion du catalogue de formations")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class TrainingCatalogController {

    private final TrainingCatalogUseCase catalogUseCase;
    private final FilialeAccessGuard     filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer une formation dans le catalogue")
    public ResponseEntity<ApiResponse<TrainingCatalogResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateTrainingCatalogRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        TrainingCatalog catalog = catalogUseCase.createCatalog(
                new TrainingCatalogUseCase.CreateCatalogCommand(
                        request.title(), request.description(), request.type(),
                        request.durationHours(), request.cost(), request.provider(),
                        filialeId, currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Formation créée", toResponse(catalog)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier une formation du catalogue")
    public ResponseEntity<ApiResponse<TrainingCatalogResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTrainingCatalogRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        TrainingCatalog catalog = catalogUseCase.updateCatalog(id, filialeId,
                new TrainingCatalogUseCase.UpdateCatalogCommand(
                        request.title(), request.description(), request.type(),
                        request.durationHours(), request.cost(), request.provider()));
        return ResponseEntity.ok(ApiResponse.ok("Formation mise à jour", toResponse(catalog)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Obtenir une formation par ID")
    public ResponseEntity<ApiResponse<TrainingCatalogResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(catalogUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Lister le catalogue de formations")
    public ResponseEntity<ApiResponse<PageResponse<TrainingCatalogResponse>>> list(
            @PathVariable UUID filialeId,
            @RequestParam(required = false) TrainingType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<TrainingCatalog> result = catalogUseCase.listByFiliale(filialeId, type, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @DeleteMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Désactiver une formation du catalogue")
    public ResponseEntity<ApiResponse<Void>> deactivate(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        catalogUseCase.deactivateCatalog(id, filialeId);
        return ResponseEntity.ok(ApiResponse.ok("Formation désactivée"));
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Activer une formation du catalogue")
    public ResponseEntity<ApiResponse<Void>> activate(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        catalogUseCase.activateCatalog(id, filialeId);
        return ResponseEntity.ok(ApiResponse.ok("Formation activée"));
    }

    private TrainingCatalogResponse toResponse(TrainingCatalog c) {
        return TrainingCatalogResponse.builder()
                .id(c.getId())
                .title(c.getTitle())
                .description(c.getDescription())
                .type(c.getType())
                .durationHours(c.getDurationHours())
                .cost(c.getCost())
                .provider(c.getProvider())
                .filialeId(c.getFilialeId())
                .active(c.isActive())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
