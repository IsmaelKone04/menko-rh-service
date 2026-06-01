package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.User;
import com.menko.rh.domain.model.WebhookConfig;
import com.menko.rh.domain.model.WebhookDeliveryLog;
import com.menko.rh.domain.port.in.WebhookUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.CreateWebhookRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateWebhookRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.PageResponse;
import com.menko.rh.presentation.rest.dto.response.WebhookConfigResponse;
import com.menko.rh.presentation.rest.dto.response.WebhookDeliveryLogResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/webhooks")
@Tag(name = "Webhooks", description = "Configuration des webhooks sortants par filiale")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class WebhookController {

    private final WebhookUseCase     webhookUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer un webhook")
    public ResponseEntity<ApiResponse<WebhookConfigResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateWebhookRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        WebhookConfig webhook = webhookUseCase.createWebhook(
                new WebhookUseCase.CreateWebhookCommand(
                        filialeId, request.url(), request.secret(), request.events()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Webhook créé", toResponse(webhook)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Obtenir un webhook par ID")
    public ResponseEntity<ApiResponse<WebhookConfigResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(webhookUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Lister les webhooks de la filiale")
    public ResponseEntity<ApiResponse<List<WebhookConfigResponse>>> list(
            @PathVariable UUID filialeId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<WebhookConfigResponse> webhooks = webhookUseCase.listByFiliale(filialeId)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(webhooks));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Mettre à jour un webhook")
    public ResponseEntity<ApiResponse<WebhookConfigResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateWebhookRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        WebhookConfig webhook = webhookUseCase.updateWebhook(id, filialeId,
                new WebhookUseCase.UpdateWebhookCommand(
                        request.url(), request.secret(), request.events()));
        return ResponseEntity.ok(ApiResponse.ok("Webhook mis à jour", toResponse(webhook)));
    }

    @PostMapping("/{id}/toggle")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Activer/désactiver un webhook")
    public ResponseEntity<ApiResponse<WebhookConfigResponse>> toggle(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Statut du webhook modifié",
                toResponse(webhookUseCase.toggleEnabled(id, filialeId))));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Supprimer un webhook")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        webhookUseCase.deleteWebhook(id, filialeId);
        return ResponseEntity.ok(ApiResponse.ok("Webhook supprimé"));
    }

    @GetMapping("/{id}/logs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Historique des livraisons d'un webhook")
    public ResponseEntity<ApiResponse<PageResponse<WebhookDeliveryLogResponse>>> getLogs(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<WebhookDeliveryLog> result = webhookUseCase.getDeliveryLogs(id, filialeId, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toLogResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    private WebhookConfigResponse toResponse(WebhookConfig w) {
        return WebhookConfigResponse.builder()
                .id(w.getId())
                .filialeId(w.getFilialeId())
                .url(w.getUrl())
                .events(w.getEvents())
                .enabled(w.isEnabled())
                .createdAt(w.getCreatedAt())
                .updatedAt(w.getUpdatedAt())
                .build();
    }

    private WebhookDeliveryLogResponse toLogResponse(WebhookDeliveryLog l) {
        return WebhookDeliveryLogResponse.builder()
                .id(l.getId())
                .webhookConfigId(l.getWebhookConfigId())
                .eventType(l.getEventType())
                .httpStatus(l.getHttpStatus())
                .attemptCount(l.getAttemptCount())
                .deliveredAt(l.getDeliveredAt())
                .errorMessage(l.getErrorMessage())
                .createdAt(l.getCreatedAt())
                .build();
    }
}
