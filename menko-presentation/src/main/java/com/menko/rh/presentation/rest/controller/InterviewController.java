package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.InterviewUseCase;
import com.menko.rh.presentation.rest.dto.request.ScheduleInterviewRequest;
import com.menko.rh.presentation.rest.dto.request.SubmitInterviewFeedbackRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.InterviewFeedbackResponse;
import com.menko.rh.presentation.rest.dto.response.InterviewResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/interviews")
@Tag(name = "Entretiens", description = "Planification et suivi des entretiens de recrutement")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class InterviewController {

    private final InterviewUseCase   interviewUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Planifier un entretien")
    public ResponseEntity<ApiResponse<InterviewResponse>> schedule(
            @PathVariable UUID filialeId,
            @Valid @RequestBody ScheduleInterviewRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        Interview interview = interviewUseCase.scheduleInterview(
                new InterviewUseCase.ScheduleInterviewCommand(
                        request.candidateId(), filialeId, request.interviewerId(),
                        request.scheduledAt(), request.type(), request.location(), request.notes()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Entretien planifié", toResponse(interview)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Obtenir un entretien par ID")
    public ResponseEntity<ApiResponse<InterviewResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(interviewUseCase.getById(id, filialeId))));
    }

    @GetMapping("/candidates/{candidateId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'MANAGER', 'AUDITEUR')")
    @Operation(summary = "Lister les entretiens d'un candidat")
    public ResponseEntity<ApiResponse<List<InterviewResponse>>> listByCandidate(
            @PathVariable UUID filialeId,
            @PathVariable UUID candidateId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<InterviewResponse> responses = interviewUseCase.listByCandidate(candidateId, filialeId)
                .stream().map(this::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Marquer un entretien comme terminé")
    public ResponseEntity<ApiResponse<InterviewResponse>> complete(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Entretien terminé",
                toResponse(interviewUseCase.complete(id, filialeId))));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Annuler un entretien")
    public ResponseEntity<ApiResponse<InterviewResponse>> cancel(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Entretien annulé",
                toResponse(interviewUseCase.cancel(id, filialeId))));
    }

    @PostMapping("/{id}/no-show")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER')")
    @Operation(summary = "Marquer un candidat absent à l'entretien")
    public ResponseEntity<ApiResponse<InterviewResponse>> noShow(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Absence enregistrée",
                toResponse(interviewUseCase.markNoShow(id, filialeId))));
    }

    @PostMapping("/{id}/feedbacks")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'MANAGER', 'EMPLOYE')")
    @Operation(summary = "Soumettre un retour d'entretien")
    public ResponseEntity<ApiResponse<InterviewFeedbackResponse>> submitFeedback(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @Valid @RequestBody SubmitInterviewFeedbackRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        InterviewFeedback feedback = interviewUseCase.submitFeedback(
                new InterviewUseCase.SubmitFeedbackCommand(
                        id, currentUser.getId(), request.rating(),
                        request.strengths(), request.weaknesses(),
                        request.recommendation(), request.notes()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Retour soumis", toFeedbackResponse(feedback)));
    }

    @GetMapping("/{id}/feedbacks")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'DIRECTION', 'AUDITEUR')")
    @Operation(summary = "Lister les retours d'un entretien")
    public ResponseEntity<ApiResponse<List<InterviewFeedbackResponse>>> getFeedbacks(
            @PathVariable UUID filialeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<InterviewFeedbackResponse> responses = interviewUseCase.getFeedbacks(id, filialeId)
                .stream().map(this::toFeedbackResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(responses));
    }

    private InterviewResponse toResponse(Interview i) {
        return InterviewResponse.builder()
                .id(i.getId())
                .candidateId(i.getCandidateId())
                .filialeId(i.getFilialeId())
                .interviewerId(i.getInterviewerId())
                .scheduledAt(i.getScheduledAt())
                .type(i.getType())
                .status(i.getStatus())
                .location(i.getLocation())
                .notes(i.getNotes())
                .createdAt(i.getCreatedAt())
                .updatedAt(i.getUpdatedAt())
                .build();
    }

    private InterviewFeedbackResponse toFeedbackResponse(InterviewFeedback f) {
        return InterviewFeedbackResponse.builder()
                .id(f.getId())
                .interviewId(f.getInterviewId())
                .interviewerId(f.getInterviewerId())
                .rating(f.getRating())
                .strengths(f.getStrengths())
                .weaknesses(f.getWeaknesses())
                .recommendation(f.getRecommendation())
                .notes(f.getNotes())
                .createdAt(f.getCreatedAt())
                .build();
    }
}
