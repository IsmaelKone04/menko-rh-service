package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.Position;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.PositionUseCase;
import com.menko.rh.presentation.rest.dto.request.CreatePositionRequest;
import com.menko.rh.presentation.rest.dto.request.UpdatePositionRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.PositionResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/positions")
@Tag(name = "Postes", description = "Gestion des postes par filiale")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class PositionController {

    private final PositionUseCase positionUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer un poste")
    public ResponseEntity<ApiResponse<PositionResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreatePositionRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Position position = positionUseCase.createPosition(new PositionUseCase.CreatePositionCommand(
                filialeId, request.departmentId(), request.title(), request.code(),
                request.description(), request.responsibilities(), request.requiredQualifications(),
                request.level(), request.minSalary(), request.maxSalary(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Poste créé", toResponse(position)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier un poste")
    public ResponseEntity<ApiResponse<PositionResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePositionRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Position position = positionUseCase.updatePosition(new PositionUseCase.UpdatePositionCommand(
                id, filialeId, request.title(), request.description(),
                request.responsibilities(), request.requiredQualifications(),
                request.level(), request.minSalary(), request.maxSalary(), currentUser.getId()));
        return ResponseEntity.ok(ApiResponse.ok("Poste mis à jour", toResponse(position)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Obtenir un poste par ID")
    public ResponseEntity<ApiResponse<PositionResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(positionUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Lister les postes d'une filiale, avec filtre optionnel par département")
    public ResponseEntity<ApiResponse<List<PositionResponse>>> list(
            @PathVariable UUID filialeId,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(defaultValue = "false") boolean activeOnly,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<Position> positions = departmentId != null
                ? positionUseCase.listByDepartment(departmentId, filialeId, activeOnly)
                : positionUseCase.listByFiliale(filialeId, activeOnly);
        return ResponseEntity.ok(ApiResponse.ok(positions.stream().map(this::toResponse).collect(Collectors.toList())));
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Activer un poste")
    public ResponseEntity<ApiResponse<Void>> activate(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        positionUseCase.activate(id, filialeId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Poste activé"));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Désactiver un poste")
    public ResponseEntity<ApiResponse<Void>> deactivate(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        positionUseCase.deactivate(id, filialeId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Poste désactivé"));
    }

    private PositionResponse toResponse(Position p) {
        return PositionResponse.builder()
                .id(p.getId())
                .filialeId(p.getFilialeId())
                .departmentId(p.getDepartmentId())
                .title(p.getTitle())
                .code(p.getCode())
                .description(p.getDescription())
                .responsibilities(p.getResponsibilities())
                .requiredQualifications(p.getRequiredQualifications())
                .level(p.getLevel())
                .minSalary(p.getMinSalary())
                .maxSalary(p.getMaxSalary())
                .active(p.isActive())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
