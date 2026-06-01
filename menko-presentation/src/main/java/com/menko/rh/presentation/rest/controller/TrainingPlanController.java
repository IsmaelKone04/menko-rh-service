package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.TrainingPlan;
import com.menko.rh.domain.model.TrainingPlanItem;
import com.menko.rh.domain.model.TrainingPlanStatus;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.TrainingPlanUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.AddPlanItemRequest;
import com.menko.rh.presentation.rest.dto.request.CreateTrainingPlanRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.PageResponse;
import com.menko.rh.presentation.rest.dto.response.TrainingPlanItemResponse;
import com.menko.rh.presentation.rest.dto.response.TrainingPlanResponse;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/filiales/{filialeId}/training-plans")
@Tag(name = "Plans de formation", description = "Gestion des plans de formation annuels")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class TrainingPlanController {

    private final TrainingPlanUseCase planUseCase;
    private final FilialeAccessGuard  filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer un plan de formation annuel")
    public ResponseEntity<ApiResponse<TrainingPlanResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateTrainingPlanRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        TrainingPlan plan = planUseCase.createPlan(
                new TrainingPlanUseCase.CreatePlanCommand(
                        filialeId, request.year(), request.budget(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Plan créé", toResponse(plan)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Obtenir un plan de formation par ID")
    public ResponseEntity<ApiResponse<TrainingPlanResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(planUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Lister les plans de formation de la filiale")
    public ResponseEntity<ApiResponse<PageResponse<TrainingPlanResponse>>> list(
            @PathVariable UUID filialeId,
            @RequestParam(required = false) TrainingPlanStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<TrainingPlan> result = planUseCase.listByFiliale(filialeId, status, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @PostMapping("/{id}/items")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Ajouter une ligne au plan de formation")
    public ResponseEntity<ApiResponse<TrainingPlanItemResponse>> addItem(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody AddPlanItemRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        TrainingPlanItem item = planUseCase.addItem(id, filialeId,
                new TrainingPlanUseCase.AddPlanItemCommand(
                        request.catalogId(), request.plannedSessions(), request.allocatedBudget()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Ligne ajoutée", toItemResponse(item)));
    }

    @DeleteMapping("/{id}/items/{itemId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Supprimer une ligne du plan de formation")
    public ResponseEntity<ApiResponse<Void>> removeItem(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @PathVariable UUID itemId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        planUseCase.removeItem(id, itemId, filialeId);
        return ResponseEntity.ok(ApiResponse.ok("Ligne supprimée"));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'DIRECTION')")
    @Operation(summary = "Approuver un plan de formation")
    public ResponseEntity<ApiResponse<TrainingPlanResponse>> approve(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Plan approuvé",
                toResponse(planUseCase.approvePlan(id, filialeId, currentUser.getId()))));
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Clôturer un plan de formation")
    public ResponseEntity<ApiResponse<TrainingPlanResponse>> close(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Plan clôturé",
                toResponse(planUseCase.closePlan(id, filialeId))));
    }

    private TrainingPlanResponse toResponse(TrainingPlan p) {
        return TrainingPlanResponse.builder()
                .id(p.getId())
                .filialeId(p.getFilialeId())
                .year(p.getYear())
                .budget(p.getBudget())
                .status(p.getStatus())
                .approvedBy(p.getApprovedBy())
                .approvedAt(p.getApprovedAt())
                .items(p.getItems() == null ? List.of() :
                        p.getItems().stream().map(this::toItemResponse).toList())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }

    private TrainingPlanItemResponse toItemResponse(TrainingPlanItem i) {
        return TrainingPlanItemResponse.builder()
                .id(i.getId())
                .planId(i.getPlanId())
                .catalogId(i.getCatalogId())
                .plannedSessions(i.getPlannedSessions())
                .allocatedBudget(i.getAllocatedBudget())
                .build();
    }
}
