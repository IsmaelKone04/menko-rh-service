package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.PositionRequiredSkill;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.EmployeeSkillUseCase;
import com.menko.rh.presentation.rest.dto.request.SetPositionSkillsRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/filiales/{filialeId}/positions/{positionId}/required-skills")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Compétences requises par poste", description = "Définition du profil de compétences d'un poste")
public class PositionSkillController {

    private final EmployeeSkillUseCase employeeSkillUseCase;
    private final FilialeAccessGuard   filialeAccessGuard;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'MANAGER')")
    @Operation(summary = "Obtenir les compétences requises d'un poste")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getRequired(
            @PathVariable UUID filialeId,
            @PathVariable UUID positionId,
            @AuthenticationPrincipal User currentUser) {

        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<Map<String, Object>> skills = employeeSkillUseCase.getPositionRequiredSkills(positionId)
                .stream()
                .map(rs -> Map.<String, Object>of(
                        "positionId", rs.positionId(),
                        "skillId",    rs.skillId(),
                        "requiredLevel", rs.requiredLevel()))
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(skills));
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Définir les compétences requises d'un poste (remplace l'existant)",
               description = "Remplace entièrement la liste des compétences requises pour ce poste.")
    public ResponseEntity<ApiResponse<Void>> setRequired(
            @PathVariable UUID filialeId,
            @PathVariable UUID positionId,
            @Valid @RequestBody SetPositionSkillsRequest request,
            @AuthenticationPrincipal User currentUser) {

        filialeAccessGuard.assertAccess(filialeId, currentUser);

        List<EmployeeSkillUseCase.RequiredSkillItem> items = request.skills().stream()
                .map(r -> new EmployeeSkillUseCase.RequiredSkillItem(r.skillId(), r.requiredLevel()))
                .toList();

        employeeSkillUseCase.setPositionRequiredSkills(
                new EmployeeSkillUseCase.SetPositionSkillsCommand(positionId, filialeId, items));

        return ResponseEntity.ok(ApiResponse.ok("Compétences requises définies"));
    }
}
