package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.ShiftAssignment;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.model.WeeklySchedule;
import com.menko.rh.domain.port.in.ScheduleUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.AssignShiftRequest;
import com.menko.rh.presentation.rest.dto.request.CreateScheduleRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.PageResponse;
import com.menko.rh.presentation.rest.dto.response.ShiftAssignmentResponse;
import com.menko.rh.presentation.rest.dto.response.WeeklyScheduleResponse;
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
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/filiales/{filialeId}/schedules")
@Tag(name = "Plannings", description = "Gestion des plannings hebdomadaires et affectation des shifts")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ScheduleController {

    private final ScheduleUseCase    scheduleUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'MANAGER')")
    @Operation(summary = "Créer un planning hebdomadaire")
    public ResponseEntity<ApiResponse<WeeklyScheduleResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateScheduleRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        WeeklySchedule schedule = scheduleUseCase.createSchedule(
                new ScheduleUseCase.CreateScheduleCommand(
                        filialeId, request.departmentId(), request.weekStart(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Planning créé", toResponse(schedule)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER')")
    @Operation(summary = "Obtenir un planning par ID")
    public ResponseEntity<ApiResponse<WeeklyScheduleResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(scheduleUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER')")
    @Operation(summary = "Lister les plannings de la filiale")
    public ResponseEntity<ApiResponse<PageResponse<WeeklyScheduleResponse>>> list(
            @PathVariable UUID filialeId,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        ScheduleUseCase.ScheduleFilter filter = new ScheduleUseCase.ScheduleFilter(departmentId, weekStart);
        PagedResult<WeeklySchedule> result = scheduleUseCase.listByFiliale(filialeId, filter, page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Publier un planning (DRAFT → PUBLISHED)")
    public ResponseEntity<ApiResponse<WeeklyScheduleResponse>> publish(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Planning publié",
                toResponse(scheduleUseCase.publishSchedule(id, filialeId))));
    }

    @PostMapping("/{id}/archive")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Archiver un planning (PUBLISHED → ARCHIVED)")
    public ResponseEntity<ApiResponse<WeeklyScheduleResponse>> archive(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Planning archivé",
                toResponse(scheduleUseCase.archiveSchedule(id, filialeId))));
    }

    @PostMapping("/{id}/assignments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'MANAGER')")
    @Operation(summary = "Affecter un employé à un shift")
    public ResponseEntity<ApiResponse<ShiftAssignmentResponse>> assignShift(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody AssignShiftRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        ShiftAssignment assignment = scheduleUseCase.assignShift(
                new ScheduleUseCase.AssignShiftCommand(
                        id, filialeId, request.employeeId(),
                        request.shiftTypeId(), request.dayDate(), request.notes()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Shift affecté", toAssignmentResponse(assignment)));
    }

    @GetMapping("/{id}/assignments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER')")
    @Operation(summary = "Lister les affectations d'un planning")
    public ResponseEntity<ApiResponse<List<ShiftAssignmentResponse>>> getAssignments(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<ShiftAssignmentResponse> assignments = scheduleUseCase.getAssignments(id, filialeId)
                .stream().map(this::toAssignmentResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(assignments));
    }

    @DeleteMapping("/{id}/assignments/{assignmentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'MANAGER')")
    @Operation(summary = "Supprimer une affectation de shift")
    public ResponseEntity<ApiResponse<Void>> removeAssignment(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @PathVariable UUID assignmentId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        scheduleUseCase.removeAssignment(assignmentId, id);
        return ResponseEntity.ok(ApiResponse.ok("Affectation supprimée"));
    }

    @GetMapping("/{id}/conflicts")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'MANAGER')")
    @Operation(summary = "Détecter les conflits d'horaires dans un planning")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> detectConflicts(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<Map<String, Object>> conflicts = scheduleUseCase.detectConflicts(id, filialeId)
                .stream()
                .map(c -> Map.<String, Object>of(
                        "employeeId", c.employeeId(),
                        "dayDate", c.dayDate(),
                        "message", c.message()))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(conflicts));
    }

    private WeeklyScheduleResponse toResponse(WeeklySchedule s) {
        return WeeklyScheduleResponse.builder()
                .id(s.getId())
                .filialeId(s.getFilialeId())
                .departmentId(s.getDepartmentId())
                .weekStart(s.getWeekStart())
                .status(s.getStatus())
                .createdBy(s.getCreatedBy())
                .publishedAt(s.getPublishedAt())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }

    private ShiftAssignmentResponse toAssignmentResponse(ShiftAssignment a) {
        return ShiftAssignmentResponse.builder()
                .id(a.getId())
                .scheduleId(a.getScheduleId())
                .employeeId(a.getEmployeeId())
                .shiftTypeId(a.getShiftTypeId())
                .dayDate(a.getDayDate())
                .notes(a.getNotes())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }
}
