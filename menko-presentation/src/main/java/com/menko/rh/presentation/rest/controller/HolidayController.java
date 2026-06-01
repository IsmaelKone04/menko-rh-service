package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.Holiday;
import com.menko.rh.domain.port.in.HolidayUseCase;
import com.menko.rh.presentation.rest.dto.request.CreateHolidayRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateHolidayRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.HolidayResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/holidays")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Jours fériés", description = "Gestion des jours fériés (globaux et par filiale)")
public class HolidayController {

    private final HolidayUseCase holidayUseCase;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lister les jours fériés par année",
               description = "filialeId optionnel — retourne les jours globaux + ceux de la filiale si précisé")
    public ResponseEntity<ApiResponse<List<HolidayResponse>>> listByYear(
            @RequestParam int year,
            @RequestParam(required = false) UUID filialeId) {
        List<HolidayResponse> holidays = holidayUseCase.listByYear(filialeId, year)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(holidays));
    }

    @GetMapping("/range")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lister les jours fériés sur une plage de dates")
    public ResponseEntity<ApiResponse<List<HolidayResponse>>> listByRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) UUID filialeId) {
        List<HolidayResponse> holidays = holidayUseCase.listByRange(filialeId, from, to)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(holidays));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Détail d'un jour férié")
    public ResponseEntity<ApiResponse<HolidayResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(toResponse(holidayUseCase.getById(id))));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer un jour férié",
               description = "filialeId null = jour férié global pour toutes les filiales")
    public ResponseEntity<ApiResponse<HolidayResponse>> create(
            @Valid @RequestBody CreateHolidayRequest request) {
        Holiday holiday = holidayUseCase.create(new HolidayUseCase.CreateHolidayCommand(
                request.filialeId(), request.date(), request.label(), request.recurring()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Jour férié créé", toResponse(holiday)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier un jour férié")
    public ResponseEntity<ApiResponse<HolidayResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateHolidayRequest request) {
        Holiday updated = holidayUseCase.update(new HolidayUseCase.UpdateHolidayCommand(
                id, request.label(), request.recurring(), request.active()));
        return ResponseEntity.ok(ApiResponse.ok("Jour férié mis à jour", toResponse(updated)));
    }

    // ---- Mapper ----

    private HolidayResponse toResponse(Holiday h) {
        return HolidayResponse.builder()
                .id(h.getId())
                .filialeId(h.getFilialeId())
                .date(h.getDate())
                .label(h.getLabel())
                .recurring(h.isRecurring())
                .active(h.isActive())
                .build();
    }
}
