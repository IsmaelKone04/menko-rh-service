package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.SessionUseCase;
import com.menko.rh.presentation.rest.dto.response.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Sessions", description = "Gestion des sessions actives")
@RequiredArgsConstructor
public class SessionController {

    private final SessionUseCase sessionUseCase;

    @GetMapping("/sessions")
    @Operation(summary = "Lister les sessions actives", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<List<SessionResponse>>> getSessions(@AuthenticationPrincipal User currentUser) {
        List<SessionResponse> sessions = sessionUseCase.getActiveSessions(currentUser.getId()).stream()
                .map(t -> SessionResponse.builder()
                        .id(t.getId())
                        .deviceInfo(t.getDeviceInfo())
                        .ipAddress(t.getIpAddress())
                        .createdAt(t.getCreatedAt())
                        .expiresAt(t.getExpiresAt())
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(sessions));
    }

    @DeleteMapping("/sessions/{id}")
    @Operation(summary = "Révoquer une session", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<Void>> revokeSession(@PathVariable UUID id,
                                                            @AuthenticationPrincipal User currentUser) {
        sessionUseCase.revokeSession(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Session révoquée"));
    }

    @GetMapping("/login-history")
    @Operation(summary = "Historique des connexions", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<PageResponse<LoginHistoryResponse>>> getLoginHistory(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<LoginHistoryResponse> history = sessionUseCase.getLoginHistory(currentUser.getId(), page, size)
                .stream()
                .map(h -> LoginHistoryResponse.builder()
                        .id(h.getId())
                        .success(h.isSuccess())
                        .failureReason(h.getFailureReason())
                        .ipAddress(h.getIpAddress())
                        .userAgent(h.getUserAgent())
                        .countryCode(h.getCountryCode())
                        .city(h.getCity())
                        .createdAt(h.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(history, page, size, history.size(), 1)));
    }
}
