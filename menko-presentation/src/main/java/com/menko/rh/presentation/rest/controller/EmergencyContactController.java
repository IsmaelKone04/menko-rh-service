package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.EmergencyContact;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.EmergencyContactUseCase;
import com.menko.rh.presentation.rest.dto.request.CreateEmergencyContactRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateEmergencyContactRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.EmergencyContactResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/employees/{employeeId}/emergency-contacts")
@Tag(name = "Contacts d'urgence", description = "Gestion des contacts d'urgence d'un employé")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class EmergencyContactController {

    private final EmergencyContactUseCase emergencyContactUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Ajouter un contact d'urgence")
    public ResponseEntity<ApiResponse<EmergencyContactResponse>> create(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @Valid @RequestBody CreateEmergencyContactRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        EmergencyContact contact = emergencyContactUseCase.create(new EmergencyContactUseCase.CreateEmergencyContactCommand(
                employeeId, filialeId, request.name(), request.relationship(),
                request.phonePrimary(), request.phoneSecondary(), request.email(), request.primary()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Contact d'urgence ajouté", toResponse(contact)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier un contact d'urgence")
    public ResponseEntity<ApiResponse<EmergencyContactResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateEmergencyContactRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        EmergencyContact contact = emergencyContactUseCase.update(new EmergencyContactUseCase.UpdateEmergencyContactCommand(
                id, employeeId, filialeId, request.name(), request.relationship(),
                request.phonePrimary(), request.phoneSecondary(), request.email()));
        return ResponseEntity.ok(ApiResponse.ok("Contact d'urgence mis à jour", toResponse(contact)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'MANAGER')")
    @Operation(summary = "Lister les contacts d'urgence d'un employé")
    public ResponseEntity<ApiResponse<List<EmergencyContactResponse>>> list(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<EmergencyContactResponse> contacts = emergencyContactUseCase.listByEmployee(employeeId, filialeId)
                .stream().map(this::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(contacts));
    }

    @PutMapping("/{id}/primary")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Définir un contact d'urgence comme principal")
    public ResponseEntity<ApiResponse<Void>> setPrimary(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        emergencyContactUseCase.setPrimary(id, employeeId, filialeId);
        return ResponseEntity.ok(ApiResponse.ok("Contact principal défini"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Supprimer un contact d'urgence")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        emergencyContactUseCase.delete(id, employeeId, filialeId);
        return ResponseEntity.ok(ApiResponse.ok("Contact d'urgence supprimé"));
    }

    private EmergencyContactResponse toResponse(EmergencyContact c) {
        return EmergencyContactResponse.builder()
                .id(c.getId())
                .employeeId(c.getEmployeeId())
                .name(c.getName())
                .relationship(c.getRelationship())
                .phonePrimary(c.getPhonePrimary())
                .phoneSecondary(c.getPhoneSecondary())
                .email(c.getEmail())
                .primary(c.isPrimary())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
