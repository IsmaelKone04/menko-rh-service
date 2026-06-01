package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.EnrollmentStatus;
import com.menko.rh.domain.model.TrainingEnrollment;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.TrainingEnrollmentUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.CompleteEnrollmentRequest;
import com.menko.rh.presentation.rest.dto.request.EnrollTrainingRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.PageResponse;
import com.menko.rh.presentation.rest.dto.response.TrainingEnrollmentResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/training-enrollments")
@Tag(name = "Inscriptions formations", description = "Gestion des inscriptions aux sessions de formation")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class TrainingEnrollmentController {

    private final TrainingEnrollmentUseCase enrollmentUseCase;
    private final FilialeAccessGuard        filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Inscrire un employé à une session")
    public ResponseEntity<ApiResponse<TrainingEnrollmentResponse>> enroll(
            @PathVariable UUID filialeId,
            @Valid @RequestBody EnrollTrainingRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        TrainingEnrollment enrollment = enrollmentUseCase.enroll(filialeId,
                new TrainingEnrollmentUseCase.EnrollCommand(
                        request.sessionId(), request.employeeId(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Inscription créée", toResponse(enrollment)));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Marquer une inscription comme complétée")
    public ResponseEntity<ApiResponse<TrainingEnrollmentResponse>> complete(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody CompleteEnrollmentRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        TrainingEnrollment enrollment = enrollmentUseCase.completeEnrollment(id, filialeId,
                new TrainingEnrollmentUseCase.CompleteEnrollmentCommand(
                        request.completionDate(), request.score()));
        return ResponseEntity.ok(ApiResponse.ok("Inscription complétée", toResponse(enrollment)));
    }

    @DeleteMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Annuler une inscription")
    public ResponseEntity<ApiResponse<TrainingEnrollmentResponse>> cancel(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        TrainingEnrollment enrollment = enrollmentUseCase.cancelEnrollment(id, filialeId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Inscription annulée", toResponse(enrollment)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Obtenir une inscription par ID")
    public ResponseEntity<ApiResponse<TrainingEnrollmentResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(enrollmentUseCase.getById(id, filialeId))));
    }

    @GetMapping("/employees/{employeeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Lister les inscriptions d'un employé")
    public ResponseEntity<ApiResponse<PageResponse<TrainingEnrollmentResponse>>> listByEmployee(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @RequestParam(required = false) EnrollmentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<TrainingEnrollment> result = enrollmentUseCase.listByEmployee(employeeId, filialeId, status, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @GetMapping("/sessions/{sessionId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Lister les inscriptions d'une session")
    public ResponseEntity<ApiResponse<PageResponse<TrainingEnrollmentResponse>>> listBySession(
            @PathVariable UUID filialeId,
            @PathVariable UUID sessionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<TrainingEnrollment> result = enrollmentUseCase.listBySession(sessionId, filialeId, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    private TrainingEnrollmentResponse toResponse(TrainingEnrollment e) {
        return TrainingEnrollmentResponse.builder()
                .id(e.getId())
                .sessionId(e.getSessionId())
                .employeeId(e.getEmployeeId())
                .status(e.getStatus())
                .completionDate(e.getCompletionDate())
                .score(e.getScore())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }
}
