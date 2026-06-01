package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.CandidateUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.*;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.CandidateResponse;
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

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/filiales/{filialeId}/candidates")
@Tag(name = "Candidats", description = "Gestion du pipeline de candidats")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class CandidateController {

    private final CandidateUseCase   candidateUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer un candidat")
    public ResponseEntity<ApiResponse<CandidateResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateCandidateRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Candidate candidate = candidateUseCase.createCandidate(
                new CandidateUseCase.CreateCandidateCommand(
                        request.jobPostingId(), filialeId,
                        request.firstName(), request.lastName(),
                        request.email(), request.phone(),
                        request.cvPath(), request.source()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Candidat créé", toResponse(candidate)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier un candidat")
    public ResponseEntity<ApiResponse<CandidateResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCandidateRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Candidate candidate = candidateUseCase.updateCandidate(id, filialeId,
                new CandidateUseCase.UpdateCandidateCommand(
                        request.firstName(), request.lastName(),
                        request.phone(), request.cvPath(),
                        request.score(), request.notes()));
        return ResponseEntity.ok(ApiResponse.ok("Candidat mis à jour", toResponse(candidate)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Obtenir un candidat par ID")
    public ResponseEntity<ApiResponse<CandidateResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(candidateUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Lister les candidats d'une filiale")
    public ResponseEntity<ApiResponse<PageResponse<CandidateResponse>>> list(
            @PathVariable UUID filialeId,
            @RequestParam(required = false) UUID jobPostingId,
            @RequestParam(required = false) CandidateStatus status,
            @RequestParam(required = false) CandidateSource source,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<Candidate> result = candidateUseCase.listByFiliale(filialeId,
                new CandidateUseCase.CandidateFilter(jobPostingId, status, source, null, search), page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @GetMapping("/talent-pool")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Lister la base de talents")
    public ResponseEntity<ApiResponse<PageResponse<CandidateResponse>>> talentPool(
            @PathVariable UUID filialeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<Candidate> result = candidateUseCase.listTalentPool(filialeId, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @PostMapping("/{id}/advance-status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Faire avancer le statut d'un candidat")
    public ResponseEntity<ApiResponse<CandidateResponse>> advanceStatus(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody AdvanceCandidateStatusRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Statut mis à jour",
                toResponse(candidateUseCase.advanceStatus(id, filialeId, request.status()))));
    }

    @PostMapping("/{id}/talent-pool")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Déplacer un candidat dans la base de talents")
    public ResponseEntity<ApiResponse<CandidateResponse>> moveToTalentPool(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Candidat ajouté à la base de talents",
                toResponse(candidateUseCase.moveToTalentPool(id, filialeId))));
    }

    @PostMapping("/{id}/convert-to-employee")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Convertir un candidat en employé")
    public ResponseEntity<ApiResponse<CandidateResponse>> convertToEmployee(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody ConvertToEmployeeRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Candidat converti en employé",
                toResponse(candidateUseCase.convertToEmployee(id, filialeId, request.employeeId()))));
    }

    private CandidateResponse toResponse(Candidate c) {
        return CandidateResponse.builder()
                .id(c.getId())
                .jobPostingId(c.getJobPostingId())
                .filialeId(c.getFilialeId())
                .firstName(c.getFirstName())
                .lastName(c.getLastName())
                .email(c.getEmail())
                .phone(c.getPhone())
                .cvPath(c.getCvPath())
                .source(c.getSource())
                .status(c.getStatus())
                .score(c.getScore())
                .notes(c.getNotes())
                .inTalentPool(c.isInTalentPool())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
