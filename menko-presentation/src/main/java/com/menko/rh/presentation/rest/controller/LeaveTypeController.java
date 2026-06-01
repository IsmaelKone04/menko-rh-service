package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.LeaveType;
import com.menko.rh.domain.port.in.LeaveTypeUseCase;
import com.menko.rh.presentation.rest.dto.request.CreateLeaveTypeRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateLeaveTypeRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.LeaveTypeResponse;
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
@RequestMapping("/api/v1/leave-types")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Types de congés", description = "Référentiel des types de congés")
public class LeaveTypeController {

    private final LeaveTypeUseCase leaveTypeUseCase;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lister les types de congés")
    public ResponseEntity<ApiResponse<List<LeaveTypeResponse>>> list(
            @RequestParam(defaultValue = "true") boolean activeOnly) {
        List<LeaveTypeResponse> types = leaveTypeUseCase.listAll(activeOnly)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(types));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Détail d'un type de congé")
    public ResponseEntity<ApiResponse<LeaveTypeResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(toResponse(leaveTypeUseCase.getById(id))));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer un type de congé")
    public ResponseEntity<ApiResponse<LeaveTypeResponse>> create(
            @Valid @RequestBody CreateLeaveTypeRequest request) {
        LeaveType created = leaveTypeUseCase.create(new LeaveTypeUseCase.CreateLeaveTypeCommand(
                request.code(), request.label(), request.paid(),
                request.requiresMedicalCertificate(), request.maxDaysPerYear(), request.defaultDays()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Type de congé créé", toResponse(created)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier un type de congé")
    public ResponseEntity<ApiResponse<LeaveTypeResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateLeaveTypeRequest request) {
        LeaveType updated = leaveTypeUseCase.update(new LeaveTypeUseCase.UpdateLeaveTypeCommand(
                id, request.label(), request.paid(), request.requiresMedicalCertificate(),
                request.maxDaysPerYear(), request.defaultDays(), request.active()));
        return ResponseEntity.ok(ApiResponse.ok("Type de congé mis à jour", toResponse(updated)));
    }

    // ---- Mapper ----

    private LeaveTypeResponse toResponse(LeaveType t) {
        return LeaveTypeResponse.builder()
                .id(t.getId())
                .code(t.getCode())
                .label(t.getLabel())
                .paid(t.isPaid())
                .requiresMedicalCertificate(t.isRequiresMedicalCertificate())
                .maxDaysPerYear(t.getMaxDaysPerYear())
                .defaultDays(t.getDefaultDays())
                .active(t.isActive())
                .build();
    }
}
