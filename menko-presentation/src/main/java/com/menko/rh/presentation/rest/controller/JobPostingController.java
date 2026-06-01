package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.JobPostingUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.CreateJobPostingRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateJobPostingRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.JobPostingResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/job-postings")
@Tag(name = "Offres de poste", description = "Gestion des offres de recrutement")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class JobPostingController {

    private final JobPostingUseCase jobPostingUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer une offre de poste")
    public ResponseEntity<ApiResponse<JobPostingResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateJobPostingRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        JobPosting posting = jobPostingUseCase.createJobPosting(
                new JobPostingUseCase.CreateJobPostingCommand(
                        filialeId, request.departmentId(), request.positionId(),
                        request.title(), request.description(), request.requirements(),
                        request.contractType(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Offre créée", toResponse(posting)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier une offre de poste")
    public ResponseEntity<ApiResponse<JobPostingResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateJobPostingRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        JobPosting posting = jobPostingUseCase.updateJobPosting(id, filialeId,
                new JobPostingUseCase.UpdateJobPostingCommand(
                        request.title(), request.description(),
                        request.requirements(), request.contractType()));
        return ResponseEntity.ok(ApiResponse.ok("Offre mise à jour", toResponse(posting)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Obtenir une offre de poste par ID")
    public ResponseEntity<ApiResponse<JobPostingResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(jobPostingUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Lister les offres de poste d'une filiale")
    public ResponseEntity<ApiResponse<PageResponse<JobPostingResponse>>> list(
            @PathVariable UUID filialeId,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) ContractType contractType,
            @RequestParam(required = false) JobPostingStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<JobPosting> result = jobPostingUseCase.listByFiliale(filialeId,
                new JobPostingUseCase.JobPostingFilter(departmentId, contractType, status, search), page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Publier une offre de poste")
    public ResponseEntity<ApiResponse<JobPostingResponse>> publish(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Offre publiée",
                toResponse(jobPostingUseCase.publish(id, filialeId))));
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Clôturer une offre de poste")
    public ResponseEntity<ApiResponse<JobPostingResponse>> close(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Offre clôturée",
                toResponse(jobPostingUseCase.close(id, filialeId))));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Annuler une offre de poste")
    public ResponseEntity<ApiResponse<JobPostingResponse>> cancel(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Offre annulée",
                toResponse(jobPostingUseCase.cancel(id, filialeId))));
    }

    private JobPostingResponse toResponse(JobPosting p) {
        return JobPostingResponse.builder()
                .id(p.getId())
                .filialeId(p.getFilialeId())
                .departmentId(p.getDepartmentId())
                .positionId(p.getPositionId())
                .title(p.getTitle())
                .description(p.getDescription())
                .requirements(p.getRequirements())
                .contractType(p.getContractType())
                .status(p.getStatus())
                .publishedAt(p.getPublishedAt())
                .closedAt(p.getClosedAt())
                .createdBy(p.getCreatedBy())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
