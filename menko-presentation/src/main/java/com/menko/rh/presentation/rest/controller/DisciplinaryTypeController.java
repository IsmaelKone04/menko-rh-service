package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.DisciplinarySanctionCode;
import com.menko.rh.domain.model.DisciplinaryType;
import com.menko.rh.domain.port.in.DisciplinaryTypeUseCase;
import com.menko.rh.presentation.rest.dto.request.CreateDisciplinaryTypeRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateDisciplinaryTypeRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.DisciplinaryTypeResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/discipline/types")
@Tag(name = "Types de sanction", description = "Référentiel des types de sanction disciplinaire")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class DisciplinaryTypeController {

    private final DisciplinaryTypeUseCase typeUseCase;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer un type de sanction")
    public ResponseEntity<ApiResponse<DisciplinaryTypeResponse>> create(
            @Valid @RequestBody CreateDisciplinaryTypeRequest request) {
        DisciplinaryType type = typeUseCase.createType(
                new DisciplinaryTypeUseCase.CreateTypeCommand(
                        request.name(), request.code(), request.description(), request.legalDelayDays()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Type créé", toResponse(type)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier un type de sanction")
    public ResponseEntity<ApiResponse<DisciplinaryTypeResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateDisciplinaryTypeRequest request) {
        DisciplinaryType type = typeUseCase.updateType(id,
                new DisciplinaryTypeUseCase.UpdateTypeCommand(
                        request.name(), request.description(), request.legalDelayDays()));
        return ResponseEntity.ok(ApiResponse.ok("Type mis à jour", toResponse(type)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Obtenir un type de sanction par ID")
    public ResponseEntity<ApiResponse<DisciplinaryTypeResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(toResponse(typeUseCase.getById(id))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Lister tous les types de sanction")
    public ResponseEntity<ApiResponse<List<DisciplinaryTypeResponse>>> listAll() {
        List<DisciplinaryTypeResponse> responses = typeUseCase.listAll()
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @GetMapping("/by-code/{code}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Lister les types par code de sanction")
    public ResponseEntity<ApiResponse<List<DisciplinaryTypeResponse>>> listByCode(
            @PathVariable DisciplinarySanctionCode code) {
        List<DisciplinaryTypeResponse> responses = typeUseCase.listBySanctionCode(code)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @DeleteMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Désactiver un type de sanction")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable UUID id) {
        typeUseCase.deactivateType(id);
        return ResponseEntity.ok(ApiResponse.ok("Type désactivé"));
    }

    private DisciplinaryTypeResponse toResponse(DisciplinaryType t) {
        return DisciplinaryTypeResponse.builder()
                .id(t.getId())
                .name(t.getName())
                .code(t.getCode())
                .description(t.getDescription())
                .legalDelayDays(t.getLegalDelayDays())
                .active(t.isActive())
                .build();
    }
}
