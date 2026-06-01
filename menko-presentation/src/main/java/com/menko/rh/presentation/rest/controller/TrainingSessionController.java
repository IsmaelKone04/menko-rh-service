package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.TrainingSession;
import com.menko.rh.domain.model.TrainingSessionStatus;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.TrainingSessionUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.CreateTrainingSessionRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateTrainingSessionRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.PageResponse;
import com.menko.rh.presentation.rest.dto.response.TrainingSessionResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/training-sessions")
@Tag(name = "Sessions de formation", description = "Gestion des sessions de formation")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class TrainingSessionController {

    private final TrainingSessionUseCase sessionUseCase;
    private final FilialeAccessGuard     filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer une session de formation")
    public ResponseEntity<ApiResponse<TrainingSessionResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateTrainingSessionRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        TrainingSession session = sessionUseCase.createSession(
                new TrainingSessionUseCase.CreateSessionCommand(
                        request.catalogId(), request.startDate(), request.endDate(),
                        request.location(), request.maxParticipants(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Session créée", toResponse(session)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier une session de formation")
    public ResponseEntity<ApiResponse<TrainingSessionResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTrainingSessionRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        TrainingSession session = sessionUseCase.updateSession(id, filialeId,
                new TrainingSessionUseCase.UpdateSessionCommand(
                        request.startDate(), request.endDate(),
                        request.location(), request.maxParticipants()));
        return ResponseEntity.ok(ApiResponse.ok("Session mise à jour", toResponse(session)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Obtenir une session par ID")
    public ResponseEntity<ApiResponse<TrainingSessionResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(sessionUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Lister les sessions par catalogue")
    public ResponseEntity<ApiResponse<PageResponse<TrainingSessionResponse>>> listByCatalog(
            @PathVariable UUID filialeId,
            @RequestParam UUID catalogId,
            @RequestParam(required = false) TrainingSessionStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<TrainingSession> result = sessionUseCase.listByCatalog(catalogId, filialeId, status, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @GetMapping("/upcoming")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Lister les prochaines sessions")
    public ResponseEntity<ApiResponse<PageResponse<TrainingSessionResponse>>> listUpcoming(
            @PathVariable UUID filialeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<TrainingSession> result = sessionUseCase.listUpcoming(filialeId, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @DeleteMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Annuler une session de formation")
    public ResponseEntity<ApiResponse<Void>> cancel(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        sessionUseCase.cancelSession(id, filialeId);
        return ResponseEntity.ok(ApiResponse.ok("Session annulée"));
    }

    private TrainingSessionResponse toResponse(TrainingSession s) {
        return TrainingSessionResponse.builder()
                .id(s.getId())
                .catalogId(s.getCatalogId())
                .startDate(s.getStartDate())
                .endDate(s.getEndDate())
                .location(s.getLocation())
                .maxParticipants(s.getMaxParticipants())
                .status(s.getStatus())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
