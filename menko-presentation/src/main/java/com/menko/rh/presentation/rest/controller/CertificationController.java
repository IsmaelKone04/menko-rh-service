package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.Certification;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.CertificationUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.AddCertificationRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateCertificationRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.CertificationResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/certifications")
@Tag(name = "Certifications", description = "Gestion des certifications des employés")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class CertificationController {

    private final CertificationUseCase certificationUseCase;
    private final FilialeAccessGuard   filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Ajouter une certification à un employé")
    public ResponseEntity<ApiResponse<CertificationResponse>> add(
            @PathVariable UUID filialeId,
            @Valid @RequestBody AddCertificationRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Certification certification = certificationUseCase.addCertification(filialeId,
                new CertificationUseCase.AddCertificationCommand(
                        request.employeeId(), request.name(), request.issuer(),
                        request.obtainedDate(), request.expiryDate(),
                        request.sessionId(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Certification ajoutée", toResponse(certification)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier une certification")
    public ResponseEntity<ApiResponse<CertificationResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCertificationRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Certification certification = certificationUseCase.updateCertification(id, filialeId,
                new CertificationUseCase.UpdateCertificationCommand(
                        request.name(), request.issuer(), request.obtainedDate(), request.expiryDate()));
        return ResponseEntity.ok(ApiResponse.ok("Certification mise à jour", toResponse(certification)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Obtenir une certification par ID")
    public ResponseEntity<ApiResponse<CertificationResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(certificationUseCase.getById(id, filialeId))));
    }

    @GetMapping("/employees/{employeeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR', 'EMPLOYE')")
    @Operation(summary = "Lister les certifications d'un employé")
    public ResponseEntity<ApiResponse<PageResponse<CertificationResponse>>> listByEmployee(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<Certification> result = certificationUseCase.listByEmployee(employeeId, filialeId, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @GetMapping("/expiring")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Lister les certifications expirant avant une date")
    public ResponseEntity<ApiResponse<List<CertificationResponse>>> listExpiring(
            @PathVariable UUID filialeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate before,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<CertificationResponse> responses = certificationUseCase.listExpiringBefore(filialeId, before)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    private CertificationResponse toResponse(Certification c) {
        return CertificationResponse.builder()
                .id(c.getId())
                .employeeId(c.getEmployeeId())
                .name(c.getName())
                .issuer(c.getIssuer())
                .obtainedDate(c.getObtainedDate())
                .expiryDate(c.getExpiryDate())
                .sessionId(c.getSessionId())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
