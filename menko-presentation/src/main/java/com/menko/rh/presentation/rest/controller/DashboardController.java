package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.DashboardUseCase;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/filiales/{filialeId}/dashboard")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Dashboard RH", description = "Tableaux de bord et statistiques RH en temps réel")
public class DashboardController {

    private final DashboardUseCase dashboardUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @GetMapping("/overview")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Vue d'ensemble — KPIs principaux",
            description = "Effectifs, congés en attente, contrats expirants, visites médicales, taux turnover et absentéisme du mois courant")
    public ResponseEntity<ApiResponse<DashboardOverview>> getOverview(
            @PathVariable UUID filialeId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(dashboardUseCase.getOverview(filialeId)));
    }

    @GetMapping("/headcount-by-department")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Effectifs par département", description = "Nombre total et actifs par département")
    public ResponseEntity<ApiResponse<List<HeadcountStat>>> getHeadcountByDepartment(
            @PathVariable UUID filialeId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(dashboardUseCase.getHeadcountByDepartment(filialeId)));
    }

    @GetMapping("/turnover")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Statistiques de turnover",
            description = "12 mois si `month` absent, sinon un seul mois. Taux = départs / effectif moyen × 100")
    public ResponseEntity<ApiResponse<List<TurnoverStat>>> getTurnover(
            @PathVariable UUID filialeId,
            @RequestParam int year,
            @RequestParam(required = false) Integer month,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(
                dashboardUseCase.getTurnover(filialeId, new DashboardUseCase.PeriodFilter(year, month))));
    }

    @GetMapping("/absenteeism")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Statistiques d'absentéisme",
            description = "Taux = jours absents / (effectif × 22 jours ouvrés) × 100")
    public ResponseEntity<ApiResponse<List<AbsenteeismStat>>> getAbsenteeism(
            @PathVariable UUID filialeId,
            @RequestParam int year,
            @RequestParam(required = false) Integer month,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(
                dashboardUseCase.getAbsenteeism(filialeId, new DashboardUseCase.PeriodFilter(year, month))));
    }

    @GetMapping("/age-pyramid")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Pyramide des âges", description = "Tranches : < 25, 25-34, 35-44, 45-54, 55+ ans — répartition H/F")
    public ResponseEntity<ApiResponse<List<AgePyramidEntry>>> getAgePyramid(
            @PathVariable UUID filialeId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(dashboardUseCase.getAgePyramid(filialeId)));
    }

    @GetMapping("/contract-distribution")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Répartition par type de contrat", description = "CDI, CDD, STAGE, CONSULTANT — effectifs actifs uniquement")
    public ResponseEntity<ApiResponse<List<ContractStat>>> getContractDistribution(
            @PathVariable UUID filialeId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(dashboardUseCase.getContractDistribution(filialeId)));
    }

    @GetMapping("/gender-distribution")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Répartition hommes / femmes", description = "Effectifs actifs uniquement")
    public ResponseEntity<ApiResponse<List<GenderStat>>> getGenderDistribution(
            @PathVariable UUID filialeId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(dashboardUseCase.getGenderDistribution(filialeId)));
    }

    @GetMapping("/seniority-distribution")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Répartition par ancienneté",
            description = "Tranches : 0-1 an, 1-3 ans, 3-5 ans, 5-10 ans, 10+ ans")
    public ResponseEntity<ApiResponse<List<SeniorityStat>>> getSeniorityDistribution(
            @PathVariable UUID filialeId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(dashboardUseCase.getSeniorityDistribution(filialeId)));
    }

    @GetMapping("/alerts")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION')")
    @Operation(summary = "Alertes RH actives",
            description = "Contrats expirants (J-7 CRITICAL, J-30 HIGH), visites médicales expirées, congés en attente, évaluations")
    public ResponseEntity<ApiResponse<List<HRAlert>>> getAlerts(
            @PathVariable UUID filialeId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(dashboardUseCase.getAlerts(filialeId)));
    }
}
