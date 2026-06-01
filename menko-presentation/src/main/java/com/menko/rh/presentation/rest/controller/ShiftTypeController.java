package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.ShiftType;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.ShiftTypeUseCase;
import com.menko.rh.presentation.rest.dto.request.CreateShiftTypeRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateShiftTypeRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.ShiftTypeResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/shift-types")
@Tag(name = "Types de shifts", description = "Configuration des types de shifts de travail")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ShiftTypeController {

    private final ShiftTypeUseCase   shiftTypeUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Créer un type de shift")
    public ResponseEntity<ApiResponse<ShiftTypeResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateShiftTypeRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        ShiftType shiftType = shiftTypeUseCase.createShiftType(
                new ShiftTypeUseCase.CreateShiftTypeCommand(
                        filialeId, request.name(), request.startTime(),
                        request.endTime(), request.breakDurationMinutes(), request.color()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Type de shift créé", toResponse(shiftType)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER')")
    @Operation(summary = "Obtenir un type de shift par ID")
    public ResponseEntity<ApiResponse<ShiftTypeResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(shiftTypeUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER')")
    @Operation(summary = "Lister les types de shifts de la filiale")
    public ResponseEntity<ApiResponse<List<ShiftTypeResponse>>> list(
            @PathVariable UUID filialeId,
            @RequestParam(defaultValue = "true") boolean activeOnly,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<ShiftTypeResponse> types = shiftTypeUseCase.listByFiliale(filialeId, activeOnly)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(types));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Mettre à jour un type de shift")
    public ResponseEntity<ApiResponse<ShiftTypeResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateShiftTypeRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        ShiftType shiftType = shiftTypeUseCase.updateShiftType(id, filialeId,
                new ShiftTypeUseCase.UpdateShiftTypeCommand(
                        request.name(), request.startTime(),
                        request.endTime(), request.breakDurationMinutes(), request.color()));
        return ResponseEntity.ok(ApiResponse.ok("Type de shift mis à jour", toResponse(shiftType)));
    }

    @PostMapping("/{id}/toggle")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Activer/désactiver un type de shift")
    public ResponseEntity<ApiResponse<ShiftTypeResponse>> toggle(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Statut du type de shift modifié",
                toResponse(shiftTypeUseCase.toggleActive(id, filialeId))));
    }

    private ShiftTypeResponse toResponse(ShiftType s) {
        return ShiftTypeResponse.builder()
                .id(s.getId())
                .filialeId(s.getFilialeId())
                .name(s.getName())
                .startTime(s.getStartTime())
                .endTime(s.getEndTime())
                .breakDurationMinutes(s.getBreakDurationMinutes())
                .color(s.getColor())
                .active(s.isActive())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
