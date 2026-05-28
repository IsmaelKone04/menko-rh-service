package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.Department;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.DepartmentUseCase;
import com.menko.rh.presentation.rest.dto.request.AssignManagerRequest;
import com.menko.rh.presentation.rest.dto.request.CreateDepartmentRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateDepartmentRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.DepartmentResponse;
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
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/filiales/{filialeId}/departments")
@Tag(name = "Départements", description = "Gestion des départements par filiale")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class DepartmentController {

    private final DepartmentUseCase departmentUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer un département")
    public ResponseEntity<ApiResponse<DepartmentResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateDepartmentRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Department dept = departmentUseCase.createDepartment(new DepartmentUseCase.CreateDepartmentCommand(
                filialeId, request.parentId(), request.nom(), request.code(),
                request.description(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Département créé", toResponse(dept)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier un département")
    public ResponseEntity<ApiResponse<DepartmentResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateDepartmentRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Department dept = departmentUseCase.updateDepartment(new DepartmentUseCase.UpdateDepartmentCommand(
                id, filialeId, request.nom(), request.description(), currentUser.getId()));
        return ResponseEntity.ok(ApiResponse.ok("Département mis à jour", toResponse(dept)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Obtenir un département par ID")
    public ResponseEntity<ApiResponse<DepartmentResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(departmentUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Lister les départements d'une filiale")
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>> list(
            @PathVariable UUID filialeId,
            @RequestParam(defaultValue = "false") boolean activeOnly,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<DepartmentResponse> result = departmentUseCase.listByFiliale(filialeId, activeOnly)
                .stream().map(this::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/{id}/children")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Lister les sous-départements")
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>> listChildren(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<DepartmentResponse> result = departmentUseCase.listChildren(id, filialeId)
                .stream().map(this::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @PutMapping("/{id}/manager")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Affecter un manager à un département")
    public ResponseEntity<ApiResponse<Void>> assignManager(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody AssignManagerRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        departmentUseCase.assignManager(id, filialeId, request.managerUserId(), currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Manager affecté avec succès"));
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Activer un département")
    public ResponseEntity<ApiResponse<Void>> activate(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        departmentUseCase.activate(id, filialeId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Département activé"));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Désactiver un département")
    public ResponseEntity<ApiResponse<Void>> deactivate(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        departmentUseCase.deactivate(id, filialeId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Département désactivé"));
    }

    private DepartmentResponse toResponse(Department d) {
        return DepartmentResponse.builder()
                .id(d.getId())
                .filialeId(d.getFilialeId())
                .parentId(d.getParentId())
                .managerUserId(d.getManagerUserId())
                .nom(d.getNom())
                .code(d.getCode())
                .description(d.getDescription())
                .active(d.isActive())
                .createdAt(d.getCreatedAt())
                .updatedAt(d.getUpdatedAt())
                .build();
    }
}
