package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.DisciplinaryRecordUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.AddDisciplinaryAttachmentRequest;
import com.menko.rh.presentation.rest.dto.request.CreateDisciplinaryRecordRequest;
import com.menko.rh.presentation.rest.dto.request.NotifyDisciplinaryRecordRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.DisciplinaryAttachmentResponse;
import com.menko.rh.presentation.rest.dto.response.DisciplinaryRecordResponse;
import com.menko.rh.presentation.rest.dto.response.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/filiales/{filialeId}/disciplinary-records")
@Tag(name = "Dossiers disciplinaires", description = "Gestion des sanctions et procédures disciplinaires")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class DisciplinaryRecordController {

    private final DisciplinaryRecordUseCase recordUseCase;
    private final FilialeAccessGuard        filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer un dossier disciplinaire")
    public ResponseEntity<ApiResponse<DisciplinaryRecordResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateDisciplinaryRecordRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        DisciplinaryRecord record = recordUseCase.createRecord(
                new DisciplinaryRecordUseCase.CreateRecordCommand(
                        request.employeeId(), filialeId, request.typeId(),
                        request.description(), request.incidentDate(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Dossier créé", toResponse(record)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Obtenir un dossier disciplinaire par ID")
    public ResponseEntity<ApiResponse<DisciplinaryRecordResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(recordUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Lister les dossiers disciplinaires de la filiale")
    public ResponseEntity<ApiResponse<PageResponse<DisciplinaryRecordResponse>>> listByFiliale(
            @PathVariable UUID filialeId,
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) DisciplinarySanctionCode sanctionCode,
            @RequestParam(required = false) DisciplinaryRecordStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        DisciplinaryRecordUseCase.RecordFilter filter = new DisciplinaryRecordUseCase.RecordFilter(
                employeeId, sanctionCode, status, from, to);
        PagedResult<DisciplinaryRecord> result = recordUseCase.listByFiliale(filialeId, filter, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @GetMapping("/employees/{employeeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Lister les dossiers disciplinaires d'un employé")
    public ResponseEntity<ApiResponse<PageResponse<DisciplinaryRecordResponse>>> listByEmployee(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @RequestParam(required = false) DisciplinarySanctionCode sanctionCode,
            @RequestParam(required = false) DisciplinaryRecordStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        DisciplinaryRecordUseCase.RecordFilter filter = new DisciplinaryRecordUseCase.RecordFilter(
                employeeId, sanctionCode, status, from, to);
        PagedResult<DisciplinaryRecord> result = recordUseCase.listByEmployee(employeeId, filialeId, filter, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @PostMapping("/{id}/notify")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Notifier l'employé d'une sanction")
    public ResponseEntity<ApiResponse<DisciplinaryRecordResponse>> notify(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody NotifyDisciplinaryRecordRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Employé notifié",
                toResponse(recordUseCase.notify(id, filialeId, request.notificationDate()))));
    }

    @PostMapping("/{id}/appeal")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'EMPLOYE')")
    @Operation(summary = "Enregistrer un recours contre une sanction")
    public ResponseEntity<ApiResponse<DisciplinaryRecordResponse>> appeal(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Recours enregistré",
                toResponse(recordUseCase.appeal(id, filialeId))));
    }

    @PostMapping("/{id}/validate-rh")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Validation RH d'un dossier disciplinaire")
    public ResponseEntity<ApiResponse<DisciplinaryRecordResponse>> validateByRH(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Validation RH effectuée",
                toResponse(recordUseCase.validateByRH(id, filialeId, currentUser.getId()))));
    }

    @PostMapping("/{id}/validate-direction")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'DIRECTION')")
    @Operation(summary = "Validation Direction d'un dossier disciplinaire")
    public ResponseEntity<ApiResponse<DisciplinaryRecordResponse>> validateByDirection(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Validation Direction effectuée",
                toResponse(recordUseCase.validateByDirection(id, filialeId, currentUser.getId()))));
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Clôturer un dossier disciplinaire")
    public ResponseEntity<ApiResponse<DisciplinaryRecordResponse>> close(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Dossier clôturé",
                toResponse(recordUseCase.close(id, filialeId))));
    }

    @PostMapping("/{id}/attachments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Ajouter une pièce jointe à un dossier disciplinaire")
    public ResponseEntity<ApiResponse<DisciplinaryAttachmentResponse>> addAttachment(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody AddDisciplinaryAttachmentRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        DisciplinaryAttachment attachment = recordUseCase.addAttachment(id, filialeId,
                new DisciplinaryRecordUseCase.AddAttachmentCommand(
                        request.fileName(), request.filePath(),
                        request.fileSize(), request.fileType(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Pièce jointe ajoutée", toAttachmentResponse(attachment)));
    }

    @DeleteMapping("/{id}/attachments/{attachmentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Supprimer une pièce jointe d'un dossier disciplinaire")
    public ResponseEntity<ApiResponse<Void>> removeAttachment(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @PathVariable UUID attachmentId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        recordUseCase.removeAttachment(id, attachmentId, filialeId);
        return ResponseEntity.ok(ApiResponse.ok("Pièce jointe supprimée"));
    }

    private DisciplinaryRecordResponse toResponse(DisciplinaryRecord r) {
        return DisciplinaryRecordResponse.builder()
                .id(r.getId())
                .employeeId(r.getEmployeeId())
                .filialeId(r.getFilialeId())
                .typeId(r.getTypeId())
                .description(r.getDescription())
                .incidentDate(r.getIncidentDate())
                .notificationDate(r.getNotificationDate())
                .status(r.getStatus())
                .createdBy(r.getCreatedBy())
                .rhValidatedBy(r.getRhValidatedBy())
                .rhValidatedAt(r.getRhValidatedAt())
                .directionValidatedBy(r.getDirectionValidatedBy())
                .directionValidatedAt(r.getDirectionValidatedAt())
                .attachments(r.getAttachments() == null ? List.of() :
                        r.getAttachments().stream().map(this::toAttachmentResponse).toList())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }

    private DisciplinaryAttachmentResponse toAttachmentResponse(DisciplinaryAttachment a) {
        return DisciplinaryAttachmentResponse.builder()
                .id(a.getId())
                .recordId(a.getRecordId())
                .fileName(a.getFileName())
                .filePath(a.getFilePath())
                .fileSize(a.getFileSize())
                .fileType(a.getFileType())
                .uploadedBy(a.getUploadedBy())
                .uploadedAt(a.getUploadedAt())
                .build();
    }
}
