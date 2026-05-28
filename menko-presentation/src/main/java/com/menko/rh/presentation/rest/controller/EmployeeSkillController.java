package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.EmployeeSkill;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.EmployeeSkillUseCase;
import com.menko.rh.domain.valueobject.GapAnalysis;
import com.menko.rh.presentation.rest.dto.request.AddEmployeeSkillRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateEmployeeSkillRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.EmployeeSkillResponse;
import com.menko.rh.presentation.rest.dto.response.GapAnalysisResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/employees/{employeeId}/skills")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Compétences Employé", description = "Gestion des compétences d'un employé et gap analysis")
public class EmployeeSkillController {

    private final EmployeeSkillUseCase employeeSkillUseCase;
    private final FilialeAccessGuard   filialeAccessGuard;

    private static final String[] LEVEL_LABELS =
            {"", "Débutant", "Intermédiaire", "Confirmé", "Avancé", "Expert"};

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'MANAGER')")
    @Operation(summary = "Lister les compétences d'un employé")
    public ResponseEntity<ApiResponse<List<EmployeeSkillResponse>>> list(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @AuthenticationPrincipal User currentUser) {

        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<EmployeeSkillResponse> skills = employeeSkillUseCase.listByEmployee(employeeId, filialeId)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(skills));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Ajouter une compétence à un employé")
    public ResponseEntity<ApiResponse<EmployeeSkillResponse>> add(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @Valid @RequestBody AddEmployeeSkillRequest request,
            @AuthenticationPrincipal User currentUser) {

        filialeAccessGuard.assertAccess(filialeId, currentUser);
        EmployeeSkill skill = employeeSkillUseCase.addSkill(new EmployeeSkillUseCase.AddEmployeeSkillCommand(
                employeeId, filialeId, request.skillId(), request.currentLevel(),
                request.notes(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Compétence ajoutée", toResponse(skill)));
    }

    @PutMapping("/{skillEntryId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier le niveau d'une compétence d'un employé")
    public ResponseEntity<ApiResponse<EmployeeSkillResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @PathVariable UUID skillEntryId,
            @Valid @RequestBody UpdateEmployeeSkillRequest request,
            @AuthenticationPrincipal User currentUser) {

        filialeAccessGuard.assertAccess(filialeId, currentUser);
        EmployeeSkill skill = employeeSkillUseCase.updateSkill(new EmployeeSkillUseCase.UpdateEmployeeSkillCommand(
                skillEntryId, employeeId, filialeId, request.currentLevel(),
                request.notes(), currentUser.getId()));
        return ResponseEntity.ok(ApiResponse.ok("Compétence mise à jour", toResponse(skill)));
    }

    @DeleteMapping("/{skillEntryId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Retirer une compétence d'un employé")
    public ResponseEntity<ApiResponse<Void>> remove(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @PathVariable UUID skillEntryId,
            @AuthenticationPrincipal User currentUser) {

        filialeAccessGuard.assertAccess(filialeId, currentUser);
        employeeSkillUseCase.removeSkill(skillEntryId, employeeId, filialeId);
        return ResponseEntity.ok(ApiResponse.ok("Compétence retirée"));
    }

    @GetMapping("/gap-analysis")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'MANAGER')")
    @Operation(summary = "Gap analysis : compétences requises par un poste vs compétences acquises",
               description = "Retourne pour chaque compétence requise : niveau requis, niveau actuel, écart (gap). coveragePercent = % de compétences atteignant le niveau requis.")
    public ResponseEntity<ApiResponse<GapAnalysisResponse>> gapAnalysis(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @RequestParam UUID positionId,
            @AuthenticationPrincipal User currentUser) {

        filialeAccessGuard.assertAccess(filialeId, currentUser);
        GapAnalysis gap = employeeSkillUseCase.gapAnalysis(employeeId, positionId, filialeId);
        return ResponseEntity.ok(ApiResponse.ok(toGapResponse(gap)));
    }

    // ---- Mappers ----

    private EmployeeSkillResponse toResponse(EmployeeSkill es) {
        String levelLabel = (es.getCurrentLevel() >= 1 && es.getCurrentLevel() <= 5)
                ? LEVEL_LABELS[es.getCurrentLevel()] : "Inconnu";
        return EmployeeSkillResponse.builder()
                .id(es.getId()).employeeId(es.getEmployeeId()).skillId(es.getSkillId())
                .currentLevel(es.getCurrentLevel()).levelLabel(levelLabel)
                .notes(es.getNotes()).validatedBy(es.getValidatedBy()).validatedAt(es.getValidatedAt())
                .createdAt(es.getCreatedAt()).updatedAt(es.getUpdatedAt())
                .build();
    }

    private GapAnalysisResponse toGapResponse(GapAnalysis gap) {
        long met = gap.items().stream().filter(i -> i.gap() <= 0).count();
        List<GapAnalysisResponse.GapItem> items = gap.items().stream().map(i ->
                GapAnalysisResponse.GapItem.builder()
                        .skillId(i.skillId()).skillCode(i.skillCode()).skillLabel(i.skillLabel())
                        .requiredLevel(i.requiredLevel()).currentLevel(i.currentLevel())
                        .gap(i.gap()).acquired(i.acquired())
                        .status(i.gap() <= 0 ? "OK" : (i.acquired() ? "INSUFFISANT" : "MANQUANT"))
                        .build()
        ).toList();

        return GapAnalysisResponse.builder()
                .employeeId(gap.employeeId()).positionId(gap.positionId())
                .coveragePercent(Math.round(gap.coveragePercent() * 10.0) / 10.0)
                .totalRequired(gap.items().size()).met((int) met)
                .items(items)
                .build();
    }
}
