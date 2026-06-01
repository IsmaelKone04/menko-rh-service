package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.EvaluationCriteria;
import com.menko.rh.domain.model.EvaluationTemplate;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.EvaluationTemplateUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.AddCriteriaRequest;
import com.menko.rh.presentation.rest.dto.request.CreateEvaluationTemplateRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateEvaluationTemplateRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.EvaluationCriteriaResponse;
import com.menko.rh.presentation.rest.dto.response.EvaluationTemplateResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/evaluation-templates")
@Tag(name = "Grilles d'évaluation", description = "Gestion des modèles d'évaluation")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class EvaluationTemplateController {

    private final EvaluationTemplateUseCase templateUseCase;
    private final FilialeAccessGuard        filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer un modèle d'évaluation")
    public ResponseEntity<ApiResponse<EvaluationTemplateResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateEvaluationTemplateRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        EvaluationTemplate template = templateUseCase.createTemplate(
                new EvaluationTemplateUseCase.CreateTemplateCommand(
                        request.name(), request.description(), request.type(),
                        filialeId, currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Modèle créé", toResponse(template)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier un modèle d'évaluation")
    public ResponseEntity<ApiResponse<EvaluationTemplateResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateEvaluationTemplateRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        EvaluationTemplate template = templateUseCase.updateTemplate(id, filialeId,
                new EvaluationTemplateUseCase.UpdateTemplateCommand(request.name(), request.description()));
        return ResponseEntity.ok(ApiResponse.ok("Modèle mis à jour", toResponse(template)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Obtenir un modèle par ID")
    public ResponseEntity<ApiResponse<EvaluationTemplateResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(templateUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Lister les modèles d'évaluation")
    public ResponseEntity<ApiResponse<PageResponse<EvaluationTemplateResponse>>> list(
            @PathVariable UUID filialeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<EvaluationTemplate> result = templateUseCase.listByFiliale(filialeId, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER')")
    @Operation(summary = "Lister les modèles actifs")
    public ResponseEntity<ApiResponse<List<EvaluationTemplateResponse>>> listActive(
            @PathVariable UUID filialeId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<EvaluationTemplateResponse> responses = templateUseCase.listActiveByFiliale(filialeId)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @DeleteMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Désactiver un modèle d'évaluation")
    public ResponseEntity<ApiResponse<Void>> deactivate(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        templateUseCase.deactivateTemplate(id, filialeId);
        return ResponseEntity.ok(ApiResponse.ok("Modèle désactivé"));
    }

    @PostMapping("/{id}/criteria")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Ajouter un critère au modèle")
    public ResponseEntity<ApiResponse<EvaluationCriteriaResponse>> addCriteria(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody AddCriteriaRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        EvaluationCriteria criteria = templateUseCase.addCriteria(id, filialeId,
                new EvaluationTemplateUseCase.AddCriteriaCommand(
                        request.name(), request.description(), request.weight(), request.maxScore()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Critère ajouté", toCriteriaResponse(criteria)));
    }

    @DeleteMapping("/{id}/criteria/{criteriaId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Supprimer un critère du modèle")
    public ResponseEntity<ApiResponse<Void>> removeCriteria(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @PathVariable UUID criteriaId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        templateUseCase.removeCriteria(id, criteriaId, filialeId);
        return ResponseEntity.ok(ApiResponse.ok("Critère supprimé"));
    }

    private EvaluationTemplateResponse toResponse(EvaluationTemplate t) {
        return EvaluationTemplateResponse.builder()
                .id(t.getId())
                .name(t.getName())
                .type(t.getType())
                .filialeId(t.getFilialeId())
                .active(t.isActive())
                .criteria(t.getCriteria() == null ? List.of() :
                        t.getCriteria().stream().map(this::toCriteriaResponse).toList())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }

    private EvaluationCriteriaResponse toCriteriaResponse(EvaluationCriteria c) {
        return EvaluationCriteriaResponse.builder()
                .id(c.getId())
                .templateId(c.getTemplateId())
                .name(c.getName())
                .description(c.getDescription())
                .weight(c.getWeight())
                .maxScore(c.getMaxScore())
                .displayOrder(c.getDisplayOrder())
                .build();
    }
}
