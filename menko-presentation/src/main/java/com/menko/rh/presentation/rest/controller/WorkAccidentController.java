package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.AccidentSeverity;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.model.WorkAccident;
import com.menko.rh.domain.model.WorkAccidentStatus;
import com.menko.rh.domain.port.in.WorkAccidentUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.DeclareWorkAccidentRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateAccidentStatusRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateWorkAccidentRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.PageResponse;
import com.menko.rh.presentation.rest.dto.response.WorkAccidentResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/work-accidents")
@Tag(name = "Accidents de travail", description = "Déclaration et suivi des accidents de travail")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class WorkAccidentController {

    private final WorkAccidentUseCase workAccidentUseCase;
    private final FilialeAccessGuard  filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Déclarer un accident de travail")
    public ResponseEntity<ApiResponse<WorkAccidentResponse>> declare(
            @PathVariable UUID filialeId,
            @Valid @RequestBody DeclareWorkAccidentRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        WorkAccident accident = workAccidentUseCase.declareAccident(
                new WorkAccidentUseCase.DeclareAccidentCommand(
                        request.employeeId(), filialeId,
                        request.accidentDate(), request.declarationDate(),
                        request.description(), request.severity(),
                        request.workStoppageDays(), request.witnessNames(),
                        request.location(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Accident déclaré", toResponse(accident)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Obtenir un accident par ID")
    public ResponseEntity<ApiResponse<WorkAccidentResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(workAccidentUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Lister les accidents de la filiale")
    public ResponseEntity<ApiResponse<PageResponse<WorkAccidentResponse>>> list(
            @PathVariable UUID filialeId,
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) AccidentSeverity severity,
            @RequestParam(required = false) WorkAccidentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        WorkAccidentUseCase.AccidentFilter filter = new WorkAccidentUseCase.AccidentFilter(
                employeeId, severity, status);
        PagedResult<WorkAccident> result = workAccidentUseCase.listByFiliale(filialeId, filter, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @GetMapping("/employees/{employeeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Lister les accidents d'un employé")
    public ResponseEntity<ApiResponse<List<WorkAccidentResponse>>> listByEmployee(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<WorkAccidentResponse> accidents = workAccidentUseCase.listByEmployee(employeeId, filialeId)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(accidents));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Mettre à jour un accident")
    public ResponseEntity<ApiResponse<WorkAccidentResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateWorkAccidentRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        WorkAccident accident = workAccidentUseCase.updateAccident(id, filialeId,
                new WorkAccidentUseCase.UpdateAccidentCommand(
                        request.description(), request.severity(),
                        request.workStoppageDays(), request.witnessNames(), request.location()));
        return ResponseEntity.ok(ApiResponse.ok("Accident mis à jour", toResponse(accident)));
    }

    @PostMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Changer le statut d'un accident")
    public ResponseEntity<ApiResponse<WorkAccidentResponse>> updateStatus(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAccidentStatusRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Statut mis à jour",
                toResponse(workAccidentUseCase.updateStatus(id, filialeId, request.status()))));
    }

    @PostMapping("/{id}/cnps")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Déclarer l'accident à la CNPS")
    public ResponseEntity<ApiResponse<WorkAccidentResponse>> declareToCnps(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Accident déclaré à la CNPS",
                toResponse(workAccidentUseCase.declareToCnps(id, filialeId))));
    }

    private WorkAccidentResponse toResponse(WorkAccident a) {
        return WorkAccidentResponse.builder()
                .id(a.getId())
                .employeeId(a.getEmployeeId())
                .filialeId(a.getFilialeId())
                .accidentDate(a.getAccidentDate())
                .declarationDate(a.getDeclarationDate())
                .description(a.getDescription())
                .severity(a.getSeverity())
                .workStoppageDays(a.getWorkStoppageDays())
                .witnessNames(a.getWitnessNames())
                .location(a.getLocation())
                .cnpsDeclared(a.isCnpsDeclared())
                .cnpsDeclarationDate(a.getCnpsDeclarationDate())
                .status(a.getStatus())
                .createdBy(a.getCreatedBy())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }
}
