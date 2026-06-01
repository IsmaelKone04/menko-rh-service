package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.Notification;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.NotificationUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.CreateNotificationRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.NotificationResponse;
import com.menko.rh.presentation.rest.dto.response.PageResponse;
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

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@Tag(name = "Notifications", description = "Notifications in-app de l'utilisateur connecté")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

    private final NotificationUseCase notificationUseCase;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer une notification (usage interne/admin)")
    public ResponseEntity<ApiResponse<NotificationResponse>> create(
            @Valid @RequestBody CreateNotificationRequest request) {
        Notification notification = notificationUseCase.createNotification(
                new NotificationUseCase.CreateNotificationCommand(
                        request.recipientId(), request.filialeId(),
                        request.type(), request.title(), request.body(),
                        request.referenceType(), request.referenceId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Notification créée", toResponse(notification)));
    }

    @GetMapping
    @Operation(summary = "Lister mes notifications")
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> list(
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        PagedResult<Notification> result = notificationUseCase.listByUser(
                currentUser.getId(), unreadOnly, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Nombre de notifications non lues")
    public ResponseEntity<ApiResponse<Map<String, Long>>> countUnread(
            @AuthenticationPrincipal User currentUser) {
        long count = notificationUseCase.countUnread(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok(Map.of("unreadCount", count)));
    }

    @PatchMapping("/{id}/read")
    @Operation(summary = "Marquer une notification comme lue")
    public ResponseEntity<ApiResponse<NotificationResponse>> markAsRead(
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ApiResponse.ok("Notification marquée comme lue",
                toResponse(notificationUseCase.markAsRead(id, currentUser.getId()))));
    }

    @PatchMapping("/read-all")
    @Operation(summary = "Marquer toutes mes notifications comme lues")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(
            @AuthenticationPrincipal User currentUser) {
        notificationUseCase.markAllAsRead(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Toutes les notifications marquées comme lues"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une notification")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        notificationUseCase.deleteNotification(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Notification supprimée"));
    }

    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId())
                .recipientId(n.getRecipientId())
                .filialeId(n.getFilialeId())
                .type(n.getType())
                .title(n.getTitle())
                .body(n.getBody())
                .read(n.isRead())
                .readAt(n.getReadAt())
                .referenceType(n.getReferenceType())
                .referenceId(n.getReferenceId())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
