package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.NotificationTemplate;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.NotificationTemplateUseCase;
import com.menko.rh.presentation.rest.dto.request.CreateNotificationTemplateRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateNotificationTemplateRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.NotificationTemplateResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/notification-templates")
@Tag(name = "Templates de notifications", description = "Gestion des templates de notifications par filiale")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class NotificationTemplateController {

    private final NotificationTemplateUseCase templateUseCase;
    private final FilialeAccessGuard          filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer un template de notification")
    public ResponseEntity<ApiResponse<NotificationTemplateResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateNotificationTemplateRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        NotificationTemplate template = templateUseCase.createTemplate(
                new NotificationTemplateUseCase.CreateTemplateCommand(
                        filialeId, request.eventType(),
                        request.titleTemplate(), request.bodyTemplate()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Template créé", toResponse(template)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Obtenir un template par ID")
    public ResponseEntity<ApiResponse<NotificationTemplateResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(templateUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Lister les templates de la filiale")
    public ResponseEntity<ApiResponse<List<NotificationTemplateResponse>>> list(
            @PathVariable UUID filialeId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<NotificationTemplateResponse> templates = templateUseCase.listByFiliale(filialeId)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(templates));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Mettre à jour un template")
    public ResponseEntity<ApiResponse<NotificationTemplateResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateNotificationTemplateRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        NotificationTemplate template = templateUseCase.updateTemplate(id, filialeId,
                new NotificationTemplateUseCase.UpdateTemplateCommand(
                        request.titleTemplate(), request.bodyTemplate()));
        return ResponseEntity.ok(ApiResponse.ok("Template mis à jour", toResponse(template)));
    }

    @PostMapping("/{id}/toggle")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Activer/désactiver un template")
    public ResponseEntity<ApiResponse<NotificationTemplateResponse>> toggle(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Statut du template modifié",
                toResponse(templateUseCase.toggleEnabled(id, filialeId))));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Supprimer un template")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        templateUseCase.deleteTemplate(id, filialeId);
        return ResponseEntity.ok(ApiResponse.ok("Template supprimé"));
    }

    private NotificationTemplateResponse toResponse(NotificationTemplate t) {
        return NotificationTemplateResponse.builder()
                .id(t.getId())
                .filialeId(t.getFilialeId())
                .eventType(t.getEventType())
                .titleTemplate(t.getTitleTemplate())
                .bodyTemplate(t.getBodyTemplate())
                .enabled(t.isEnabled())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }
}
