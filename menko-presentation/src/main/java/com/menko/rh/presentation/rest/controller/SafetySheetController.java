package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.SafetySheet;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.SafetySheetUseCase;
import com.menko.rh.presentation.rest.dto.request.CreateSafetySheetRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateSafetySheetRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.SafetySheetResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/safety-sheets")
@Tag(name = "Fiches de sécurité", description = "Gestion des fiches de sécurité par poste")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class SafetySheetController {

    private final SafetySheetUseCase safetySheetUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Créer une fiche de sécurité")
    public ResponseEntity<ApiResponse<SafetySheetResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateSafetySheetRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        SafetySheet sheet = safetySheetUseCase.createSheet(
                new SafetySheetUseCase.CreateSheetCommand(
                        request.positionId(), filialeId, request.title(),
                        request.risks(), request.protectiveEquipment(),
                        request.emergencyProcedures(), request.specificInstructions(),
                        currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Fiche de sécurité créée", toResponse(sheet)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR', 'MANAGER', 'EMPLOYE')")
    @Operation(summary = "Obtenir une fiche de sécurité par ID")
    public ResponseEntity<ApiResponse<SafetySheetResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(safetySheetUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR', 'MANAGER', 'EMPLOYE')")
    @Operation(summary = "Lister les fiches de sécurité de la filiale")
    public ResponseEntity<ApiResponse<List<SafetySheetResponse>>> list(
            @PathVariable UUID filialeId,
            @RequestParam(required = false) UUID positionId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<SafetySheetResponse> sheets = safetySheetUseCase.listByFiliale(filialeId, positionId)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(sheets));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Mettre à jour une fiche de sécurité (incrémente la version)")
    public ResponseEntity<ApiResponse<SafetySheetResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSafetySheetRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        SafetySheet sheet = safetySheetUseCase.updateSheet(id, filialeId,
                new SafetySheetUseCase.UpdateSheetCommand(
                        request.title(), request.risks(), request.protectiveEquipment(),
                        request.emergencyProcedures(), request.specificInstructions()));
        return ResponseEntity.ok(ApiResponse.ok("Fiche mise à jour (v" + sheet.getVersion() + ")", toResponse(sheet)));
    }

    @PostMapping("/{id}/archive")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Archiver une fiche de sécurité")
    public ResponseEntity<ApiResponse<SafetySheetResponse>> archive(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Fiche archivée",
                toResponse(safetySheetUseCase.archiveSheet(id, filialeId))));
    }

    private SafetySheetResponse toResponse(SafetySheet s) {
        return SafetySheetResponse.builder()
                .id(s.getId())
                .positionId(s.getPositionId())
                .filialeId(s.getFilialeId())
                .title(s.getTitle())
                .risks(s.getRisks())
                .protectiveEquipment(s.getProtectiveEquipment())
                .emergencyProcedures(s.getEmergencyProcedures())
                .specificInstructions(s.getSpecificInstructions())
                .version(s.getVersion())
                .active(s.isActive())
                .createdBy(s.getCreatedBy())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
