package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.PayrollElement;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.PayrollElementUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.CreatePayrollElementRequest;
import com.menko.rh.presentation.rest.dto.request.UpdatePayrollElementRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.PageResponse;
import com.menko.rh.presentation.rest.dto.response.PayrollElementResponse;
import com.menko.rh.presentation.rest.dto.response.PayrollMonthlySummaryResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/payroll-elements")
@Tag(name = "Préparation Paie", description = "Gestion des éléments variables de paie par filiale")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class PayrollElementController {

    private final PayrollElementUseCase payrollElementUseCase;
    private final FilialeAccessGuard    filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer un élément de paie")
    public ResponseEntity<ApiResponse<PayrollElementResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreatePayrollElementRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PayrollElement element = payrollElementUseCase.create(
                new PayrollElementUseCase.CreatePayrollElementCommand(
                        request.employeeId(), filialeId,
                        request.year(), request.month(),
                        request.elementType(), request.label(),
                        request.amount(), request.description(),
                        currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Élément de paie créé", toResponse(element)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier un élément de paie")
    public ResponseEntity<ApiResponse<PayrollElementResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePayrollElementRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PayrollElement element = payrollElementUseCase.update(id, filialeId,
                new PayrollElementUseCase.UpdatePayrollElementCommand(
                        request.elementType(), request.label(),
                        request.amount(), request.description()));
        return ResponseEntity.ok(ApiResponse.ok("Élément de paie mis à jour", toResponse(element)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Supprimer un élément de paie")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        payrollElementUseCase.delete(id, filialeId);
        return ResponseEntity.ok(ApiResponse.ok("Élément de paie supprimé"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'DIRECTION')")
    @Operation(summary = "Obtenir un élément de paie par ID")
    public ResponseEntity<ApiResponse<PayrollElementResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(payrollElementUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'DIRECTION')")
    @Operation(summary = "Lister les éléments de paie d'une filiale pour une période")
    public ResponseEntity<ApiResponse<PageResponse<PayrollElementResponse>>> list(
            @PathVariable UUID filialeId,
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<PayrollElement> result = payrollElementUseCase.listByFilialeAndPeriod(filialeId, year, month, page, size);
        List<PayrollElementResponse> content = result.content().stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(
                PageResponse.of(content, page, size, result.totalElements(), result.totalPages())));
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'DIRECTION', 'MANAGER')")
    @Operation(summary = "Éléments de paie d'un employé pour une période")
    public ResponseEntity<ApiResponse<List<PayrollElementResponse>>> getByEmployee(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @RequestParam int year,
            @RequestParam int month,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<PayrollElementResponse> elements = payrollElementUseCase
                .getByEmployee(employeeId, filialeId, year, month)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(elements));
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'DIRECTION')")
    @Operation(summary = "Résumé mensuel des éléments de paie (totaux par type)")
    public ResponseEntity<ApiResponse<PayrollMonthlySummaryResponse>> getSummary(
            @PathVariable UUID filialeId,
            @RequestParam int year,
            @RequestParam int month,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PayrollElementUseCase.PayrollMonthlySummary summary =
                payrollElementUseCase.getMonthlySummary(filialeId, year, month);
        PayrollMonthlySummaryResponse response = PayrollMonthlySummaryResponse.builder()
                .filialeId(summary.filialeId())
                .year(summary.year())
                .month(summary.month())
                .totalBonuses(summary.totalBonuses())
                .totalDeductions(summary.totalDeductions())
                .totalAdvances(summary.totalAdvances())
                .totalAllowances(summary.totalAllowances())
                .totalOther(summary.totalOther())
                .elementCount(summary.elementCount())
                .employeeCount(summary.employeeCount())
                .build();
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    private PayrollElementResponse toResponse(PayrollElement e) {
        return PayrollElementResponse.builder()
                .id(e.id())
                .employeeId(e.employeeId())
                .filialeId(e.filialeId())
                .year(e.year())
                .month(e.month())
                .elementType(e.elementType())
                .label(e.label())
                .amount(e.amount())
                .description(e.description())
                .createdBy(e.createdBy())
                .createdAt(e.createdAt())
                .updatedAt(e.updatedAt())
                .build();
    }
}
