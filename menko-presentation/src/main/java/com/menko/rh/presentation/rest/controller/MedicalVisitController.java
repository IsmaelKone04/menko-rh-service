package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.MedicalVisit;
import com.menko.rh.domain.model.MedicalVisitResult;
import com.menko.rh.domain.model.MedicalVisitType;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.MedicalVisitUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.CreateMedicalVisitRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateMedicalVisitRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.MedicalVisitResponse;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/filiales/{filialeId}/medical-visits")
@Tag(name = "Visites médicales", description = "Gestion des visites médicales des employés")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class MedicalVisitController {

    private final MedicalVisitUseCase medicalVisitUseCase;
    private final FilialeAccessGuard  filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Enregistrer une visite médicale")
    public ResponseEntity<ApiResponse<MedicalVisitResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateMedicalVisitRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        MedicalVisit visit = medicalVisitUseCase.createVisit(
                new MedicalVisitUseCase.CreateVisitCommand(
                        request.employeeId(), filialeId,
                        request.visitDate(), request.visitType(), request.result(),
                        request.doctorName(), request.nextVisitDate(),
                        request.restrictions(), request.notes(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Visite médicale enregistrée", toResponse(visit)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Obtenir une visite médicale par ID")
    public ResponseEntity<ApiResponse<MedicalVisitResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(medicalVisitUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Lister les visites médicales de la filiale")
    public ResponseEntity<ApiResponse<PageResponse<MedicalVisitResponse>>> list(
            @PathVariable UUID filialeId,
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) MedicalVisitType visitType,
            @RequestParam(required = false) MedicalVisitResult result,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        MedicalVisitUseCase.VisitFilter filter = new MedicalVisitUseCase.VisitFilter(
                employeeId, visitType, result);
        PagedResult<MedicalVisit> pageResult = medicalVisitUseCase.listByFiliale(filialeId, filter, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                pageResult.content().stream().map(this::toResponse).toList(),
                pageResult.page(), pageResult.size(), pageResult.totalElements(), pageResult.totalPages())));
    }

    @GetMapping("/employees/{employeeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Lister les visites médicales d'un employé")
    public ResponseEntity<ApiResponse<List<MedicalVisitResponse>>> listByEmployee(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<MedicalVisitResponse> visits = medicalVisitUseCase.listByEmployee(employeeId, filialeId)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(visits));
    }

    @GetMapping("/expiring")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Visites médicales expirant dans les N prochains jours")
    public ResponseEntity<ApiResponse<List<MedicalVisitResponse>>> listExpiring(
            @PathVariable UUID filialeId,
            @RequestParam(defaultValue = "30") int daysAhead,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<MedicalVisitResponse> visits = medicalVisitUseCase.listExpiring(filialeId, daysAhead)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(visits));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Mettre à jour une visite médicale")
    public ResponseEntity<ApiResponse<MedicalVisitResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateMedicalVisitRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        MedicalVisit visit = medicalVisitUseCase.updateVisit(id, filialeId,
                new MedicalVisitUseCase.UpdateVisitCommand(
                        request.result(), request.doctorName(),
                        request.nextVisitDate(), request.restrictions(), request.notes()));
        return ResponseEntity.ok(ApiResponse.ok("Visite médicale mise à jour", toResponse(visit)));
    }

    private MedicalVisitResponse toResponse(MedicalVisit v) {
        return MedicalVisitResponse.builder()
                .id(v.getId())
                .employeeId(v.getEmployeeId())
                .filialeId(v.getFilialeId())
                .visitDate(v.getVisitDate())
                .visitType(v.getVisitType())
                .result(v.getResult())
                .doctorName(v.getDoctorName())
                .nextVisitDate(v.getNextVisitDate())
                .restrictions(v.getRestrictions())
                .notes(v.getNotes())
                .createdBy(v.getCreatedBy())
                .createdAt(v.getCreatedAt())
                .updatedAt(v.getUpdatedAt())
                .build();
    }
}
