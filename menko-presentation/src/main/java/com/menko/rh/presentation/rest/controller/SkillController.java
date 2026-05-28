package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.Skill;
import com.menko.rh.domain.model.SkillCategory;
import com.menko.rh.domain.model.SkillType;
import com.menko.rh.domain.port.in.SkillUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.CreateSkillCategoryRequest;
import com.menko.rh.presentation.rest.dto.request.CreateSkillRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateSkillRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.PageResponse;
import com.menko.rh.presentation.rest.dto.response.SkillCategoryResponse;
import com.menko.rh.presentation.rest.dto.response.SkillResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/skills")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Référentiel Compétences", description = "Gestion du référentiel de compétences")
public class SkillController {

    private final SkillUseCase skillUseCase;

    // ---- Catégories ----

    @GetMapping("/categories")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lister les catégories de compétences")
    public ResponseEntity<ApiResponse<List<SkillCategoryResponse>>> listCategories(
            @RequestParam(defaultValue = "true") boolean activeOnly) {
        List<SkillCategoryResponse> categories = skillUseCase.listCategories(activeOnly)
                .stream().map(this::toCategoryResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(categories));
    }

    @PostMapping("/categories")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer une catégorie de compétences")
    public ResponseEntity<ApiResponse<SkillCategoryResponse>> createCategory(
            @Valid @RequestBody CreateSkillCategoryRequest request) {
        SkillCategory category = skillUseCase.createCategory(new SkillUseCase.CreateSkillCategoryCommand(
                request.code(), request.label(), request.type(), request.description()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Catégorie créée", toCategoryResponse(category)));
    }

    // ---- Compétences ----

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lister les compétences",
               description = "Filtrable par categoryId, type (TECHNICAL/MANAGERIAL/TRANSVERSAL), activeOnly et search (libellé)")
    public ResponseEntity<ApiResponse<PageResponse<SkillResponse>>> listSkills(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) SkillType type,
            @RequestParam(defaultValue = "true") boolean activeOnly,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PagedResult<Skill> result = skillUseCase.listSkills(
                new SkillUseCase.SkillFilter(categoryId, type, activeOnly, search), page, size);

        PageResponse<SkillResponse> pageResponse = PageResponse.of(
                result.content().stream().map(this::toSkillResponse).toList(),
                page, size, result.totalElements(), result.totalPages());

        return ResponseEntity.ok(ApiResponse.ok(pageResponse));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Détail d'une compétence")
    public ResponseEntity<ApiResponse<SkillResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(toSkillResponse(skillUseCase.getById(id))));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer une compétence")
    public ResponseEntity<ApiResponse<SkillResponse>> create(
            @Valid @RequestBody CreateSkillRequest request) {
        Skill skill = skillUseCase.createSkill(new SkillUseCase.CreateSkillCommand(
                request.categoryId(), request.code(), request.label(), request.description()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Compétence créée", toSkillResponse(skill)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier une compétence")
    public ResponseEntity<ApiResponse<SkillResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSkillRequest request) {
        Skill skill = skillUseCase.updateSkill(new SkillUseCase.UpdateSkillCommand(
                id, request.label(), request.description(), request.active()));
        return ResponseEntity.ok(ApiResponse.ok("Compétence mise à jour", toSkillResponse(skill)));
    }

    // ---- Mappers ----

    private SkillCategoryResponse toCategoryResponse(SkillCategory c) {
        return SkillCategoryResponse.builder()
                .id(c.getId()).code(c.getCode()).label(c.getLabel())
                .type(c.getType()).description(c.getDescription()).active(c.isActive())
                .build();
    }

    private SkillResponse toSkillResponse(Skill s) {
        return SkillResponse.builder()
                .id(s.getId()).categoryId(s.getCategoryId()).code(s.getCode())
                .label(s.getLabel()).description(s.getDescription())
                .active(s.isActive()).createdAt(s.getCreatedAt())
                .build();
    }
}
