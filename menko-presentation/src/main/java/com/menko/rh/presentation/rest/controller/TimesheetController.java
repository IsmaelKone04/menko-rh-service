package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.OvertimeRequest;
import com.menko.rh.domain.model.OvertimeStatus;
import com.menko.rh.domain.model.Timesheet;
import com.menko.rh.domain.model.TimesheetStatus;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.TimesheetUseCase;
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

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/filiales/{filialeId}")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Pointage & Présence", description = "Gestion du pointage, feuilles de temps et heures supplémentaires")
public class TimesheetController {

    private final TimesheetUseCase timesheetUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    // ---- Pointage ----

    @PostMapping("/timesheets/check-in")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'MANAGER', 'EMPLOYE')")
    @Operation(summary = "Enregistrer une entrée (check-in)")
    public ResponseEntity<ApiResponse<TimesheetResponse>> checkIn(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CheckInRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Timesheet timesheet = timesheetUseCase.checkIn(new TimesheetUseCase.CheckInCommand(
                request.employeeId(), filialeId, request.checkIn()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Check-in enregistré", toResponse(timesheet)));
    }

    @PostMapping("/timesheets/check-out")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'MANAGER', 'EMPLOYE')")
    @Operation(summary = "Enregistrer une sortie (check-out)")
    public ResponseEntity<ApiResponse<TimesheetResponse>> checkOut(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CheckOutRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Timesheet timesheet = timesheetUseCase.checkOut(new TimesheetUseCase.CheckOutCommand(
                request.employeeId(), filialeId, request.date(), request.checkOut()));
        return ResponseEntity.ok(ApiResponse.ok("Check-out enregistré", toResponse(timesheet)));
    }

    @PutMapping("/timesheets/admin")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Saisie / correction manuelle d'une feuille de temps (admin RH)")
    public ResponseEntity<ApiResponse<TimesheetResponse>> upsert(
            @PathVariable UUID filialeId,
            @Valid @RequestBody UpsertTimesheetRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Timesheet timesheet = timesheetUseCase.upsertTimesheet(new TimesheetUseCase.UpsertTimesheetCommand(
                request.employeeId(), filialeId, request.date(),
                request.checkIn(), request.checkOut(), request.status(),
                request.leaveRequestId(), request.notes(), currentUser.getId()));
        return ResponseEntity.ok(ApiResponse.ok("Feuille de temps mise à jour", toResponse(timesheet)));
    }

    @GetMapping("/timesheets/employees/{employeeId}/date/{date}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Feuille de temps d'un employé pour une date donnée")
    public ResponseEntity<ApiResponse<TimesheetResponse>> getByEmployeeAndDate(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(
                toResponse(timesheetUseCase.getByEmployeeAndDate(employeeId, date, filialeId))));
    }

    @GetMapping("/timesheets/employees/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Historique de pointage d'un employé",
               description = "Filtrable par status, dateFrom, dateTo")
    public ResponseEntity<ApiResponse<PageResponse<TimesheetResponse>>> listByEmployee(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @RequestParam(required = false) TimesheetStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<Timesheet> result = timesheetUseCase.listByEmployee(employeeId, filialeId,
                new TimesheetUseCase.TimesheetFilter(status, dateFrom, dateTo, employeeId), page, size);
        return ResponseEntity.ok(ApiResponse.ok(toPageResponse(result, page, size)));
    }

    @GetMapping("/timesheets")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Liste des feuilles de temps par filiale",
               description = "Filtrable par status, dateFrom, dateTo, employeeId")
    public ResponseEntity<ApiResponse<PageResponse<TimesheetResponse>>> listByFiliale(
            @PathVariable UUID filialeId,
            @RequestParam(required = false) TimesheetStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<Timesheet> result = timesheetUseCase.listByFiliale(filialeId,
                new TimesheetUseCase.TimesheetFilter(status, dateFrom, dateTo, employeeId), page, size);
        return ResponseEntity.ok(ApiResponse.ok(toPageResponse(result, page, size)));
    }

    // ---- Heures supplémentaires ----

    @PostMapping("/overtime")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'MANAGER', 'EMPLOYE')")
    @Operation(summary = "Soumettre une demande d'heures supplémentaires")
    public ResponseEntity<ApiResponse<OvertimeRequestResponse>> submitOvertime(
            @PathVariable UUID filialeId,
            @Valid @RequestBody SubmitOvertimeRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        OvertimeRequest created = timesheetUseCase.submitOvertimeRequest(new TimesheetUseCase.SubmitOvertimeCommand(
                request.employeeId(), filialeId, request.date(),
                request.plannedHours(), request.reason(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Demande d'heures supplémentaires soumise", toOvertimeResponse(created)));
    }

    @GetMapping("/overtime/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Détail d'une demande d'heures supplémentaires")
    public ResponseEntity<ApiResponse<OvertimeRequestResponse>> getOvertime(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(
                toOvertimeResponse(timesheetUseCase.getOvertimeById(id, filialeId))));
    }

    @GetMapping("/overtime")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER')")
    @Operation(summary = "Lister les demandes d'heures supplémentaires par filiale")
    public ResponseEntity<ApiResponse<PageResponse<OvertimeRequestResponse>>> listOvertime(
            @PathVariable UUID filialeId,
            @RequestParam(required = false) OvertimeStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<OvertimeRequest> result = timesheetUseCase.listOvertimeByFiliale(
                filialeId, status, page, size);
        return ResponseEntity.ok(ApiResponse.ok(toOvertimePageResponse(result, page, size)));
    }

    @PostMapping("/overtime/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Approuver une demande d'heures supplémentaires")
    public ResponseEntity<ApiResponse<OvertimeRequestResponse>> approveOvertime(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody ApproveOvertimeRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        OvertimeRequest updated = timesheetUseCase.approveOvertime(new TimesheetUseCase.ApproveOvertimeCommand(
                id, filialeId, currentUser.getId(), request.actualHours(), request.comment()));
        return ResponseEntity.ok(ApiResponse.ok("Heures supplémentaires approuvées", toOvertimeResponse(updated)));
    }

    @PostMapping("/overtime/{id}/reject")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Refuser une demande d'heures supplémentaires")
    public ResponseEntity<ApiResponse<OvertimeRequestResponse>> rejectOvertime(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody RejectOvertimeRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        OvertimeRequest updated = timesheetUseCase.rejectOvertime(new TimesheetUseCase.RejectOvertimeCommand(
                id, filialeId, currentUser.getId(), request.comment()));
        return ResponseEntity.ok(ApiResponse.ok("Heures supplémentaires refusées", toOvertimeResponse(updated)));
    }

    // ---- Mappers ----

    private TimesheetResponse toResponse(Timesheet t) {
        return TimesheetResponse.builder()
                .id(t.getId())
                .employeeId(t.getEmployeeId())
                .filialeId(t.getFilialeId())
                .date(t.getDate())
                .checkIn(t.getCheckIn())
                .checkOut(t.getCheckOut())
                .plannedCheckIn(t.getPlannedCheckIn())
                .plannedCheckOut(t.getPlannedCheckOut())
                .breakDurationMinutes(t.getBreakDurationMinutes())
                .workedMinutes(t.getWorkedMinutes())
                .lateMinutes(t.getLateMinutes())
                .overtimeMinutes(t.getOvertimeMinutes())
                .status(t.getStatus())
                .leaveRequestId(t.getLeaveRequestId())
                .notes(t.getNotes())
                .validatedBy(t.getValidatedBy())
                .validatedAt(t.getValidatedAt())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }

    private OvertimeRequestResponse toOvertimeResponse(OvertimeRequest o) {
        return OvertimeRequestResponse.builder()
                .id(o.getId())
                .employeeId(o.getEmployeeId())
                .filialeId(o.getFilialeId())
                .date(o.getDate())
                .plannedHours(o.getPlannedHours())
                .actualHours(o.getActualHours())
                .reason(o.getReason())
                .status(o.getStatus())
                .managerId(o.getManagerId())
                .managerComment(o.getManagerComment())
                .validatedAt(o.getValidatedAt())
                .createdBy(o.getCreatedBy())
                .createdAt(o.getCreatedAt())
                .updatedAt(o.getUpdatedAt())
                .build();
    }

    private PageResponse<TimesheetResponse> toPageResponse(PagedResult<Timesheet> result, int page, int size) {
        return PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                page, size, result.totalElements(), result.totalPages());
    }

    private PageResponse<OvertimeRequestResponse> toOvertimePageResponse(
            PagedResult<OvertimeRequest> result, int page, int size) {
        return PageResponse.of(
                result.content().stream().map(this::toOvertimeResponse).toList(),
                page, size, result.totalElements(), result.totalPages());
    }
}
