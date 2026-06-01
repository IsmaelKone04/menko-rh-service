package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.ReportUseCase;
import com.menko.rh.domain.valueobject.ReportFormat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/filiales/{filialeId}/reports")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Rapports & Exports", description = "Génération de rapports RH (PDF, Excel, CSV)")
public class ReportController {

    private final ReportUseCase reportUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @GetMapping("/personnel-register")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Registre du personnel",
            description = "Export réglementaire complet : matricule, état civil, poste, contrat, CNPS. Formats : PDF, EXCEL, CSV")
    public ResponseEntity<byte[]> getPersonnelRegister(
            @PathVariable UUID filialeId,
            @RequestParam(defaultValue = "PDF") ReportFormat format,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return toFileResponse(reportUseCase.generatePersonnelRegister(filialeId, format));
    }

    @GetMapping("/monthly-hr")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Rapport RH mensuel",
            description = "Par employé : solde congés, jours présences/absences du mois. Formats : PDF, EXCEL, CSV")
    public ResponseEntity<byte[]> getMonthlyHr(
            @PathVariable UUID filialeId,
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam(defaultValue = "PDF") ReportFormat format,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return toFileResponse(reportUseCase.generateMonthlyHrReport(filialeId, year, month, format));
    }

    @GetMapping("/leaves")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Export des congés",
            description = "Toutes les demandes de congés sur une période. Paramètres : from (ISO date), to (ISO date). Formats : PDF, EXCEL, CSV")
    public ResponseEntity<byte[]> getLeaves(
            @PathVariable UUID filialeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "EXCEL") ReportFormat format,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return toFileResponse(reportUseCase.generateLeaveExport(filialeId, from, to, format));
    }

    @GetMapping("/attendance")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Export des présences",
            description = "Pointages (entrée, sortie, retards, heures sup) sur une période. Formats : PDF, EXCEL, CSV")
    public ResponseEntity<byte[]> getAttendance(
            @PathVariable UUID filialeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "EXCEL") ReportFormat format,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return toFileResponse(reportUseCase.generateAttendanceExport(filialeId, from, to, format));
    }

    @GetMapping("/disciplinary")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Rapport disciplinaire annuel",
            description = "Toutes les sanctions de l'année : avertissements, mises à pied, licenciements. Formats : PDF, EXCEL, CSV")
    public ResponseEntity<byte[]> getDisciplinary(
            @PathVariable UUID filialeId,
            @RequestParam int year,
            @RequestParam(defaultValue = "PDF") ReportFormat format,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return toFileResponse(reportUseCase.generateDisciplinaryReport(filialeId, year, format));
    }

    @GetMapping("/payroll")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'DIRECTION')")
    @Operation(summary = "Données de paie",
            description = "Structure paie par employé. Note : module paie phase 19 — montants financiers à zéro. Formats : PDF, EXCEL, CSV")
    public ResponseEntity<byte[]> getPayroll(
            @PathVariable UUID filialeId,
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam(defaultValue = "EXCEL") ReportFormat format,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return toFileResponse(reportUseCase.generatePayrollData(filialeId, year, month, format));
    }

    private ResponseEntity<byte[]> toFileResponse(ReportUseCase.ReportResult result) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, result.contentType())
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + result.filename() + "\"")
                .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(result.content().length))
                .body(result.content());
    }
}
