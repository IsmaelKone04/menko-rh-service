package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.port.in.AuditUseCase;
import com.menko.rh.domain.valueobject.ReportFormat;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.AuditLogResponse;
import com.menko.rh.presentation.rest.dto.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/admin/audit")
@Tag(name = "Audit & Traçabilité", description = "Logs d'audit et traçabilité des actions")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'AUDITEUR')")
public class AuditController {

    private final AuditUseCase auditUseCase;

    @GetMapping("/export")
    @Operation(summary = "Exporter les logs d'audit en CSV")
    @SuppressWarnings("null")
    public ResponseEntity<byte[]> exportLogs(
            @RequestParam(required = false) UUID actorId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) UUID filialeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        AuditUseCase.AuditExportResult result = auditUseCase.exportLogs(
                new AuditUseCase.AuditFilter(actorId, action, entityType, filialeId, from, to),
                ReportFormat.CSV);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(result.contentType()));
        headers.setContentDisposition(ContentDisposition.attachment().filename(result.filename()).build());
        return ResponseEntity.ok().headers(headers).body(result.content());
    }

    @GetMapping("/logs")
    @Operation(summary = "Rechercher dans les logs d'audit")
    public ResponseEntity<ApiResponse<PageResponse<AuditLogResponse>>> searchLogs(
            @RequestParam(required = false) UUID actorId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) UUID filialeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        AuditUseCase.AuditLogPage result = auditUseCase.searchLogs(
                new AuditUseCase.AuditFilter(actorId, action, entityType, filialeId, from, to), page, size);

        List<AuditLogResponse> responses = result.content().stream()
                .map(l -> AuditLogResponse.builder()
                        .id(l.getId())
                        .actorId(l.getActorId())
                        .actorEmail(l.getActorEmail())
                        .action(l.getAction())
                        .entityType(l.getEntityType())
                        .entityId(l.getEntityId())
                        .ipAddress(l.getIpAddress())
                        .filialeId(l.getFilialeId())
                        .success(l.isSuccess())
                        .errorMessage(l.getErrorMessage())
                        .createdAt(l.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(responses, page, size,
                result.totalElements(), result.totalPages())));
    }
}
