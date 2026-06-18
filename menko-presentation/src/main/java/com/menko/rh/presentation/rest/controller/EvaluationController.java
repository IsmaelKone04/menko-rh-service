package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.EvaluationUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.CreateEvaluationRequest;
import com.menko.rh.presentation.rest.dto.request.SubmitEvaluationScoresRequest;
import com.menko.rh.presentation.rest.dto.request.ValidateCommentRequest;
import com.menko.rh.presentation.rest.dto.response.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/filiales/{filialeId}/evaluations")
@Tag(name = "Évaluations", description = "Gestion des évaluations des employés")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class EvaluationController {

    private final EvaluationUseCase  evaluationUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Créer une évaluation")
    public ResponseEntity<ApiResponse<EvaluationResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateEvaluationRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Evaluation evaluation = evaluationUseCase.createEvaluation(
                new EvaluationUseCase.CreateEvaluationCommand(
                        request.templateId(), request.employeeId(), filialeId,
                        request.evaluatorId(), request.type(),
                        request.periodStart(), request.periodEnd(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Évaluation créée", toResponse(evaluation)));
    }

    @PostMapping("/{id}/submit-scores")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Soumettre les scores d'une évaluation")
    public ResponseEntity<ApiResponse<EvaluationResponse>> submitScores(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody SubmitEvaluationScoresRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<EvaluationUseCase.SubmitEvaluationCommand.ScoreEntry> entries = request.scores().stream()
                .map(s -> new EvaluationUseCase.SubmitEvaluationCommand.ScoreEntry(
                        s.criteriaId(), s.score(), s.comment()))
                .toList();
        Evaluation evaluation = evaluationUseCase.submitScores(id, filialeId,
                new EvaluationUseCase.SubmitEvaluationCommand(entries, request.generalComment(), currentUser.getId()));
        return ResponseEntity.ok(ApiResponse.ok("Scores soumis", toResponse(evaluation)));
    }

    @PostMapping("/{id}/validate-manager")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Validation manager d'une évaluation")
    public ResponseEntity<ApiResponse<EvaluationResponse>> validateByManager(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody(required = false) ValidateCommentRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        String comment = request != null ? request.comment() : null;
        Evaluation evaluation = evaluationUseCase.validateByManager(id, filialeId, currentUser.getId(), comment);
        return ResponseEntity.ok(ApiResponse.ok("Validation manager effectuée", toResponse(evaluation)));
    }

    @PostMapping("/{id}/validate-rh")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Validation RH d'une évaluation")
    public ResponseEntity<ApiResponse<EvaluationResponse>> validateByRH(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody(required = false) ValidateCommentRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        String comment = request != null ? request.comment() : null;
        Evaluation evaluation = evaluationUseCase.validateByRH(id, filialeId, currentUser.getId(), comment);
        return ResponseEntity.ok(ApiResponse.ok("Validation RH effectuée", toResponse(evaluation)));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Clôturer une évaluation")
    public ResponseEntity<ApiResponse<EvaluationResponse>> complete(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Évaluation clôturée",
                toResponse(evaluationUseCase.complete(id, filialeId))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Obtenir une évaluation par ID")
    public ResponseEntity<ApiResponse<EvaluationResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(evaluationUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Lister les évaluations de la filiale")
    public ResponseEntity<ApiResponse<PageResponse<EvaluationResponse>>> listByFiliale(
            @PathVariable UUID filialeId,
            @RequestParam(required = false) EvaluationType type,
            @RequestParam(required = false) EvaluationStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStart,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEnd,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        EvaluationUseCase.EvaluationFilter filter = new EvaluationUseCase.EvaluationFilter(
                null, type, status, periodStart, periodEnd);
        PagedResult<Evaluation> result = evaluationUseCase.listByFiliale(filialeId, filter, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @GetMapping("/employees/{employeeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Lister les évaluations d'un employé")
    public ResponseEntity<ApiResponse<PageResponse<EvaluationResponse>>> listByEmployee(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @RequestParam(required = false) EvaluationType type,
            @RequestParam(required = false) EvaluationStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStart,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEnd,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        EvaluationUseCase.EvaluationFilter filter = new EvaluationUseCase.EvaluationFilter(
                employeeId, type, status, periodStart, periodEnd);
        PagedResult<Evaluation> result = evaluationUseCase.listByEmployee(employeeId, filialeId, filter, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Lister les évaluations en attente pour l'évaluateur courant")
    public ResponseEntity<ApiResponse<PageResponse<EvaluationResponse>>> listPending(
            @PathVariable UUID filialeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<Evaluation> result = evaluationUseCase.listPendingForEvaluator(
                currentUser.getId(), filialeId, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @GetMapping("/{id}/scores")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Obtenir les scores d'une évaluation")
    public ResponseEntity<ApiResponse<List<EvaluationScoreResponse>>> getScores(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<EvaluationScoreResponse> scores = evaluationUseCase.getScores(id, filialeId)
                .stream().map(this::toScoreResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(scores));
    }

    private EvaluationResponse toResponse(Evaluation e) {
        return EvaluationResponse.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .templateId(e.getTemplateId())
                .filialeId(e.getFilialeId())
                .evaluatorId(e.getEvaluatorId())
                .periodStart(e.getPeriodStart())
                .periodEnd(e.getPeriodEnd())
                .type(e.getType())
                .status(e.getStatus())
                .overallScore(e.getOverallScore())
                .managerComment(e.getManagerComment())
                .rhComment(e.getRhComment())
                .remarks(e.getRemarks())
                .recommendations(e.getRecommendations())
                .scores(e.getScores() == null ? List.of() :
                        e.getScores().stream().map(this::toScoreResponse).toList())
                .submittedAt(e.getSubmittedAt())
                .managerValidatedAt(e.getManagerValidatedAt())
                .rhValidatedAt(e.getRhValidatedAt())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private EvaluationScoreResponse toScoreResponse(EvaluationScore s) {
        return EvaluationScoreResponse.builder()
                .id(s.getId())
                .evaluationId(s.getEvaluationId())
                .criteriaId(s.getCriteriaId())
                .score(s.getScore())
                .comment(s.getComment())
                .build();
    }
}
