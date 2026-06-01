package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.LeaveBalance;
import com.menko.rh.domain.model.LeaveRequest;
import com.menko.rh.domain.model.LeaveRequestStatus;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.LeaveUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.*;
import com.menko.rh.presentation.rest.dto.response.*;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/filiales/{filialeId}/leaves")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Congés & Absences", description = "Gestion des demandes de congés et soldes")
public class LeaveController {

    private final LeaveUseCase leaveUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    // ---- Demandes ----

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'MANAGER', 'EMPLOYE')")
    @Operation(summary = "Soumettre une demande de congé")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> submit(
            @PathVariable UUID filialeId,
            @Valid @RequestBody SubmitLeaveRequestRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        LeaveRequest created = leaveUseCase.submitRequest(new LeaveUseCase.SubmitLeaveRequestCommand(
                request.employeeId(), filialeId, request.leaveTypeId(),
                request.startDate(), request.endDate(),
                request.halfDay(), request.halfDayPeriod(),
                request.reason(), request.attachmentPath(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Demande de congé soumise", toResponse(created)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'EMPLOYE')")
    @Operation(summary = "Annuler une demande de congé")
    public ResponseEntity<ApiResponse<Void>> cancel(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        leaveUseCase.cancelRequest(id, currentUser.getId(), filialeId);
        return ResponseEntity.ok(ApiResponse.ok("Demande annulée", null));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Détail d'une demande de congé")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(leaveUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Lister les demandes de congés par filiale",
               description = "Filtrable par status, dateFrom, dateTo")
    public ResponseEntity<ApiResponse<PageResponse<LeaveRequestResponse>>> listByFiliale(
            @PathVariable UUID filialeId,
            @RequestParam(required = false) LeaveRequestStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<LeaveRequest> result = leaveUseCase.listByFiliale(filialeId,
                new LeaveUseCase.LeaveRequestFilter(null, null, status, dateFrom, dateTo), page, size);
        return ResponseEntity.ok(ApiResponse.ok(toPageResponse(result, page, size)));
    }

    @GetMapping("/employees/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lister les demandes de congés d'un employé")
    public ResponseEntity<ApiResponse<PageResponse<LeaveRequestResponse>>> listByEmployee(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @RequestParam(required = false) LeaveRequestStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<LeaveRequest> result = leaveUseCase.listByEmployee(employeeId, filialeId,
                new LeaveUseCase.LeaveRequestFilter(employeeId, null, status, dateFrom, dateTo), page, size);
        return ResponseEntity.ok(ApiResponse.ok(toPageResponse(result, page, size)));
    }

    @GetMapping("/pending/manager")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Demandes de congés en attente de validation manager",
               description = "Retourne les demandes de l'équipe directe du manager connecté")
    public ResponseEntity<ApiResponse<PageResponse<LeaveRequestResponse>>> listPendingForManager(
            @PathVariable UUID filialeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<LeaveRequest> result = leaveUseCase.listPendingForManager(
                currentUser.getId(), filialeId, page, size);
        return ResponseEntity.ok(ApiResponse.ok(toPageResponse(result, page, size)));
    }

    // ---- Workflow approbation ----

    @PostMapping("/{id}/manager-approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Approbation manager d'une demande de congé")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> managerApprove(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody ApproveLeaveRequestRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        LeaveRequest updated = leaveUseCase.managerApprove(new LeaveUseCase.ApproveLeaveRequestCommand(
                id, filialeId, currentUser.getId(), request.comment()));
        return ResponseEntity.ok(ApiResponse.ok("Approuvé par le manager", toResponse(updated)));
    }

    @PostMapping("/{id}/manager-reject")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Refus manager d'une demande de congé")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> managerReject(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody RejectLeaveRequestRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        LeaveRequest updated = leaveUseCase.managerReject(new LeaveUseCase.RejectLeaveRequestCommand(
                id, filialeId, currentUser.getId(), request.comment()));
        return ResponseEntity.ok(ApiResponse.ok("Refusé par le manager", toResponse(updated)));
    }

    @PostMapping("/{id}/rh-approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Approbation RH d'une demande de congé")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> rhApprove(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody ApproveLeaveRequestRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        LeaveRequest updated = leaveUseCase.rhApprove(new LeaveUseCase.ApproveLeaveRequestCommand(
                id, filialeId, currentUser.getId(), request.comment()));
        return ResponseEntity.ok(ApiResponse.ok("Approuvé par les RH", toResponse(updated)));
    }

    @PostMapping("/{id}/rh-reject")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Refus RH d'une demande de congé")
    public ResponseEntity<ApiResponse<LeaveRequestResponse>> rhReject(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody RejectLeaveRequestRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        LeaveRequest updated = leaveUseCase.rhReject(new LeaveUseCase.RejectLeaveRequestCommand(
                id, filialeId, currentUser.getId(), request.comment()));
        return ResponseEntity.ok(ApiResponse.ok("Refusé par les RH", toResponse(updated)));
    }

    // ---- Soldes ----

    @GetMapping("/balances/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lister les soldes de congés d'un employé pour une année")
    public ResponseEntity<ApiResponse<List<LeaveBalanceResponse>>> listBalances(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @RequestParam int year,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<LeaveBalanceResponse> balances = leaveUseCase.listBalances(employeeId, year, filialeId)
                .stream().map(this::toBalanceResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(balances));
    }

    @GetMapping("/balances/{employeeId}/leave-type/{leaveTypeId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Solde d'un type de congé spécifique pour un employé")
    public ResponseEntity<ApiResponse<LeaveBalanceResponse>> getBalance(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @PathVariable UUID leaveTypeId,
            @RequestParam int year,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        LeaveBalance balance = leaveUseCase.getBalance(employeeId, leaveTypeId, year, filialeId);
        return ResponseEntity.ok(ApiResponse.ok(toBalanceResponse(balance)));
    }

    @PostMapping("/balances/credit")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créditer des jours de congé à un employé")
    public ResponseEntity<ApiResponse<LeaveBalanceResponse>> creditBalance(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreditLeaveBalanceRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        LeaveBalance balance = leaveUseCase.creditBalance(
                request.employeeId(), request.leaveTypeId(), request.year(),
                request.days(), filialeId);
        return ResponseEntity.ok(ApiResponse.ok("Solde crédité", toBalanceResponse(balance)));
    }

    // ---- Mappers ----

    private LeaveRequestResponse toResponse(LeaveRequest r) {
        return LeaveRequestResponse.builder()
                .id(r.getId())
                .employeeId(r.getEmployeeId())
                .filialeId(r.getFilialeId())
                .leaveTypeId(r.getLeaveTypeId())
                .startDate(r.getStartDate())
                .endDate(r.getEndDate())
                .daysCount(r.getDaysCount())
                .halfDay(r.isHalfDay())
                .halfDayPeriod(r.getHalfDayPeriod())
                .reason(r.getReason())
                .status(r.getStatus())
                .managerId(r.getManagerId())
                .managerComment(r.getManagerComment())
                .managerValidatedAt(r.getManagerValidatedAt())
                .rhId(r.getRhId())
                .rhComment(r.getRhComment())
                .rhValidatedAt(r.getRhValidatedAt())
                .attachmentPath(r.getAttachmentPath())
                .createdBy(r.getCreatedBy())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }

    private LeaveBalanceResponse toBalanceResponse(LeaveBalance b) {
        BigDecimal remaining = b.getTotalDays()
                .subtract(b.getUsedDays())
                .subtract(b.getPendingDays());
        return LeaveBalanceResponse.builder()
                .id(b.getId())
                .employeeId(b.getEmployeeId())
                .leaveTypeId(b.getLeaveTypeId())
                .year(b.getYear())
                .totalDays(b.getTotalDays())
                .usedDays(b.getUsedDays())
                .pendingDays(b.getPendingDays())
                .remainingDays(remaining)
                .updatedAt(b.getUpdatedAt())
                .build();
    }

    private PageResponse<LeaveRequestResponse> toPageResponse(PagedResult<LeaveRequest> result, int page, int size) {
        return PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                page, size, result.totalElements(), result.totalPages());
    }
}
