package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.Objective;
import com.menko.rh.domain.model.ObjectiveProgress;
import com.menko.rh.domain.model.ObjectiveStatus;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.ObjectiveUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.AddProgressRequest;
import com.menko.rh.presentation.rest.dto.request.CreateObjectiveRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateObjectiveRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.ObjectiveProgressResponse;
import com.menko.rh.presentation.rest.dto.response.ObjectiveResponse;
import com.menko.rh.presentation.rest.dto.response.PageResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/objectives")
@Tag(name = "Objectifs", description = "Gestion des objectifs SMART des employés")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ObjectiveController {

    private final ObjectiveUseCase   objectiveUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Créer un objectif")
    public ResponseEntity<ApiResponse<ObjectiveResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateObjectiveRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Objective objective = objectiveUseCase.createObjective(
                new ObjectiveUseCase.CreateObjectiveCommand(
                        request.employeeId(), filialeId, request.evaluationId(),
                        request.title(), request.description(),
                        request.dueDate(), request.targetValue(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Objectif créé", toResponse(objective)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Modifier un objectif")
    public ResponseEntity<ApiResponse<ObjectiveResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateObjectiveRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Objective objective = objectiveUseCase.updateObjective(id, filialeId,
                new ObjectiveUseCase.UpdateObjectiveCommand(
                        request.title(), request.description(), request.dueDate(), request.targetValue()));
        return ResponseEntity.ok(ApiResponse.ok("Objectif mis à jour", toResponse(objective)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Obtenir un objectif par ID")
    public ResponseEntity<ApiResponse<ObjectiveResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(objectiveUseCase.getById(id, filialeId))));
    }

    @GetMapping("/employees/{employeeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Lister les objectifs d'un employé")
    public ResponseEntity<ApiResponse<PageResponse<ObjectiveResponse>>> listByEmployee(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @RequestParam(required = false) ObjectiveStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<Objective> result = objectiveUseCase.listByEmployee(employeeId, filialeId, status, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @GetMapping("/by-evaluation/{evaluationId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Lister les objectifs liés à une évaluation")
    public ResponseEntity<ApiResponse<List<ObjectiveResponse>>> listByEvaluation(
            @PathVariable UUID filialeId,
            @PathVariable UUID evaluationId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<ObjectiveResponse> responses = objectiveUseCase.listByEvaluation(evaluationId, filialeId)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PostMapping("/{id}/progress")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER', 'EMPLOYE')")
    @Operation(summary = "Ajouter une progression à un objectif")
    public ResponseEntity<ApiResponse<ObjectiveProgressResponse>> addProgress(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody AddProgressRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        ObjectiveProgress progress = objectiveUseCase.addProgress(id, filialeId,
                new ObjectiveUseCase.AddProgressCommand(
                        request.progressValue(), request.comment(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Progression enregistrée", toProgressResponse(progress)));
    }

    @GetMapping("/{id}/progress")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Obtenir l'historique de progression d'un objectif")
    public ResponseEntity<ApiResponse<List<ObjectiveProgressResponse>>> getProgress(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<ObjectiveProgressResponse> responses = objectiveUseCase.getProgress(id, filialeId)
                .stream().map(this::toProgressResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Marquer un objectif comme atteint")
    public ResponseEntity<ApiResponse<ObjectiveResponse>> complete(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Objectif complété",
                toResponse(objectiveUseCase.complete(id, filialeId))));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Annuler un objectif")
    public ResponseEntity<ApiResponse<ObjectiveResponse>> cancel(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Objectif annulé",
                toResponse(objectiveUseCase.cancel(id, filialeId))));
    }

    private ObjectiveResponse toResponse(Objective o) {
        return ObjectiveResponse.builder()
                .id(o.getId())
                .employeeId(o.getEmployeeId())
                .filialeId(o.getFilialeId())
                .title(o.getTitle())
                .description(o.getDescription())
                .targetDate(o.getTargetDate())
                .status(o.getStatus())
                .createdBy(o.getCreatedBy())
                .progressHistory(o.getProgressHistory() == null ? List.of() :
                        o.getProgressHistory().stream().map(this::toProgressResponse).toList())
                .managerValidatedAt(o.getManagerValidatedAt())
                .createdAt(o.getCreatedAt())
                .updatedAt(o.getUpdatedAt())
                .build();
    }

    private ObjectiveProgressResponse toProgressResponse(ObjectiveProgress p) {
        return ObjectiveProgressResponse.builder()
                .id(p.getId())
                .objectiveId(p.getObjectiveId())
                .note(p.getNote())
                .progressPct(p.getProgressPct())
                .notedBy(p.getNotedBy())
                .notedAt(p.getNotedAt())
                .build();
    }
}
