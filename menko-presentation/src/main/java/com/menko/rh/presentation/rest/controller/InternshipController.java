package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.InternshipUseCase;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.presentation.rest.dto.request.*;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.InternshipEvaluationResponse;
import com.menko.rh.presentation.rest.dto.response.InternshipResponse;
import com.menko.rh.presentation.rest.dto.response.PageResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/internships")
@Tag(name = "Stagiaires", description = "Gestion des conventions et suivi des stagiaires")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class InternshipController {

    private final InternshipUseCase  internshipUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Créer une convention de stage")
    public ResponseEntity<ApiResponse<InternshipResponse>> create(
            @PathVariable UUID filialeId,
            @Valid @RequestBody CreateInternshipRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        InternshipAgreement internship = internshipUseCase.createInternship(
                new InternshipUseCase.CreateInternshipCommand(
                        filialeId, request.departmentId(),
                        request.studentFirstName(), request.studentLastName(),
                        request.studentEmail(), request.studentPhone(),
                        request.school(), request.schoolTutor(),
                        request.companyTutorId(), request.subject(),
                        request.startDate(), request.endDate(), currentUser.getId(),
                        request.residenceAddress(), request.nationality(),
                        request.dateOfBirth(), request.gender(),
                        request.qualification(), request.contractReference(),
                        request.stipend(), request.observations()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Convention créée", toResponse(internship)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier une convention de stage")
    public ResponseEntity<ApiResponse<InternshipResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateInternshipRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        InternshipAgreement internship = internshipUseCase.updateInternship(id, filialeId,
                new InternshipUseCase.UpdateInternshipCommand(
                        request.studentPhone(), request.studentEmail(),
                        request.school(), request.schoolTutor(),
                        request.companyTutorId(), request.subject(),
                        request.startDate(), request.endDate(),
                        request.residenceAddress(), request.nationality(),
                        request.dateOfBirth(), request.gender(),
                        request.qualification(), request.stipend(), request.observations()));
        return ResponseEntity.ok(ApiResponse.ok("Convention mise à jour", toResponse(internship)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Obtenir une convention de stage par ID")
    public ResponseEntity<ApiResponse<InternshipResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(internshipUseCase.getById(id, filialeId))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Lister les stages d'une filiale")
    public ResponseEntity<ApiResponse<PageResponse<InternshipResponse>>> list(
            @PathVariable UUID filialeId,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) InternshipStatus status,
            @RequestParam(required = false) UUID companyTutorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        PagedResult<InternshipAgreement> result = internshipUseCase.listByFiliale(filialeId,
                new InternshipUseCase.InternshipFilter(departmentId, status, companyTutorId), page, size);
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(
                result.content().stream().map(this::toResponse).toList(),
                result.page(), result.size(), result.totalElements(), result.totalPages())));
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Activer un stage")
    public ResponseEntity<ApiResponse<InternshipResponse>> activate(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Stage activé",
                toResponse(internshipUseCase.activate(id, filialeId))));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Clôturer un stage")
    public ResponseEntity<ApiResponse<InternshipResponse>> complete(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Stage clôturé",
                toResponse(internshipUseCase.complete(id, filialeId))));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Annuler un stage")
    public ResponseEntity<ApiResponse<InternshipResponse>> cancel(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Stage annulé",
                toResponse(internshipUseCase.cancel(id, filialeId))));
    }

    @PostMapping("/{id}/convert-to-employee")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Convertir un stagiaire en employé")
    public ResponseEntity<ApiResponse<InternshipResponse>> convertToEmployee(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody ConvertToEmployeeRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Stagiaire converti en employé",
                toResponse(internshipUseCase.convertToEmployee(id, filialeId, request.employeeId()))));
    }

    @PostMapping("/{id}/evaluations")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Évaluer un stagiaire")
    public ResponseEntity<ApiResponse<InternshipEvaluationResponse>> evaluate(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody EvaluateInternshipRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        InternshipEvaluation evaluation = internshipUseCase.evaluate(
                new InternshipUseCase.EvaluateInternshipCommand(
                        id, currentUser.getId(), request.evaluationDate(),
                        request.technicalRating(), request.professionalRating(),
                        request.overallRating(), request.strengths(),
                        request.improvements(), request.comments(), request.recommendation()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Évaluation enregistrée", toEvalResponse(evaluation)));
    }

    @GetMapping("/{id}/evaluations")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Lister les évaluations d'un stage")
    public ResponseEntity<ApiResponse<List<InternshipEvaluationResponse>>> getEvaluations(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<InternshipEvaluationResponse> responses = internshipUseCase.getEvaluations(id, filialeId)
                .stream().map(this::toEvalResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    private InternshipResponse toResponse(InternshipAgreement i) {
        return InternshipResponse.builder()
                .id(i.getId())
                .filialeId(i.getFilialeId())
                .departmentId(i.getDepartmentId())
                .studentFirstName(i.getStudentFirstName())
                .studentLastName(i.getStudentLastName())
                .studentEmail(i.getStudentEmail())
                .studentPhone(i.getStudentPhone())
                .school(i.getSchool())
                .schoolTutor(i.getSchoolTutor())
                .companyTutorId(i.getCompanyTutorId())
                .subject(i.getSubject())
                .startDate(i.getStartDate())
                .endDate(i.getEndDate())
                .status(i.getStatus())
                .convertedEmployeeId(i.getConvertedEmployeeId())
                .createdBy(i.getCreatedBy())
                .createdAt(i.getCreatedAt())
                .updatedAt(i.getUpdatedAt())
                .residenceAddress(i.getResidenceAddress())
                .nationality(i.getNationality())
                .dateOfBirth(i.getDateOfBirth())
                .gender(i.getGender())
                .qualification(i.getQualification())
                .contractReference(i.getContractReference())
                .stipend(i.getStipend())
                .observations(i.getObservations())
                .build();
    }

    private InternshipEvaluationResponse toEvalResponse(InternshipEvaluation ev) {
        return InternshipEvaluationResponse.builder()
                .id(ev.getId())
                .internshipId(ev.getInternshipId())
                .evaluatorId(ev.getEvaluatorId())
                .evaluationDate(ev.getEvaluationDate())
                .technicalRating(ev.getTechnicalRating())
                .professionalRating(ev.getProfessionalRating())
                .overallRating(ev.getOverallRating())
                .strengths(ev.getStrengths())
                .improvements(ev.getImprovements())
                .comments(ev.getComments())
                .recommendation(ev.getRecommendation())
                .createdAt(ev.getCreatedAt())
                .build();
    }
}
