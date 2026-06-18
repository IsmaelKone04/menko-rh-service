package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.InternshipNotFoundException;
import com.menko.rh.domain.exception.InvalidInternshipStatusException;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.InternshipUseCase;
import com.menko.rh.domain.port.out.InternshipRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InternshipUseCaseImpl implements InternshipUseCase {

    private final InternshipRepository repository;

    @Override
    public InternshipAgreement createInternship(CreateInternshipCommand cmd) {
        InternshipAgreement internship = InternshipAgreement.builder()
                .id(UUID.randomUUID())
                .filialeId(cmd.filialeId())
                .departmentId(cmd.departmentId())
                .studentFirstName(cmd.studentFirstName())
                .studentLastName(cmd.studentLastName())
                .studentEmail(cmd.studentEmail())
                .studentPhone(cmd.studentPhone())
                .school(cmd.school())
                .schoolTutor(cmd.schoolTutor())
                .companyTutorId(cmd.companyTutorId())
                .subject(cmd.subject())
                .startDate(cmd.startDate())
                .endDate(cmd.endDate())
                .status(InternshipStatus.PENDING)
                .createdBy(cmd.createdBy())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .residenceAddress(cmd.residenceAddress())
                .nationality(cmd.nationality())
                .dateOfBirth(cmd.dateOfBirth())
                .gender(cmd.gender())
                .qualification(cmd.qualification())
                .contractReference(cmd.contractReference())
                .stipend(cmd.stipend())
                .observations(cmd.observations())
                .build();
        return repository.save(internship);
    }

    @Override
    public InternshipAgreement updateInternship(UUID id, UUID filialeId, UpdateInternshipCommand cmd) {
        InternshipAgreement existing = findOrThrow(id, filialeId);
        return repository.save(existing.toBuilder()
                .studentPhone(cmd.studentPhone())
                .studentEmail(cmd.studentEmail())
                .school(cmd.school())
                .schoolTutor(cmd.schoolTutor())
                .companyTutorId(cmd.companyTutorId())
                .subject(cmd.subject())
                .startDate(cmd.startDate())
                .endDate(cmd.endDate())
                .residenceAddress(cmd.residenceAddress())
                .nationality(cmd.nationality())
                .dateOfBirth(cmd.dateOfBirth())
                .gender(cmd.gender())
                .qualification(cmd.qualification())
                .stipend(cmd.stipend())
                .observations(cmd.observations())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public InternshipAgreement activate(UUID id, UUID filialeId) {
        InternshipAgreement existing = findOrThrow(id, filialeId);
        assertStatus(existing, InternshipStatus.PENDING, "activation");
        return repository.save(existing.toBuilder()
                .status(InternshipStatus.ACTIVE)
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public InternshipAgreement complete(UUID id, UUID filialeId) {
        InternshipAgreement existing = findOrThrow(id, filialeId);
        assertStatus(existing, InternshipStatus.ACTIVE, "clôture");
        return repository.save(existing.toBuilder()
                .status(InternshipStatus.COMPLETED)
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public InternshipAgreement cancel(UUID id, UUID filialeId) {
        InternshipAgreement existing = findOrThrow(id, filialeId);
        if (existing.getStatus() == InternshipStatus.COMPLETED) {
            throw new InvalidInternshipStatusException(
                    "Impossible d'annuler un stage déjà terminé");
        }
        return repository.save(existing.toBuilder()
                .status(InternshipStatus.CANCELLED)
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public InternshipAgreement convertToEmployee(UUID id, UUID filialeId, UUID employeeId) {
        InternshipAgreement existing = findOrThrow(id, filialeId);
        if (existing.getStatus() != InternshipStatus.COMPLETED) {
            throw new InvalidInternshipStatusException(
                    "La conversion requiert un stage COMPLETED, statut actuel : " + existing.getStatus());
        }
        return repository.save(existing.toBuilder()
                .convertedEmployeeId(employeeId)
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public InternshipAgreement getById(UUID id, UUID filialeId) {
        return findOrThrow(id, filialeId);
    }

    @Override
    public PagedResult<InternshipAgreement> listByFiliale(UUID filialeId, InternshipFilter filter, int page, int size) {
        return repository.findByFilialeId(filialeId, filter.departmentId(),
                filter.status(), filter.companyTutorId(), page, size);
    }

    @Override
    public InternshipEvaluation evaluate(EvaluateInternshipCommand cmd) {
        findOrThrow(cmd.internshipId(), null);
        InternshipEvaluation evaluation = InternshipEvaluation.builder()
                .id(UUID.randomUUID())
                .internshipId(cmd.internshipId())
                .evaluatorId(cmd.evaluatorId())
                .evaluationDate(cmd.evaluationDate())
                .technicalRating(cmd.technicalRating())
                .professionalRating(cmd.professionalRating())
                .overallRating(cmd.overallRating())
                .strengths(cmd.strengths())
                .improvements(cmd.improvements())
                .comments(cmd.comments())
                .recommendation(cmd.recommendation())
                .createdAt(LocalDateTime.now())
                .build();
        return repository.saveEvaluation(evaluation);
    }

    @Override
    public List<InternshipEvaluation> getEvaluations(UUID internshipId, UUID filialeId) {
        findOrThrow(internshipId, filialeId);
        return repository.findEvaluationsByInternshipId(internshipId);
    }

    private InternshipAgreement findOrThrow(UUID id, UUID filialeId) {
        if (filialeId != null) {
            return repository.findByIdAndFilialeId(id, filialeId)
                    .orElseThrow(() -> new InternshipNotFoundException(id.toString()));
        }
        return repository.findById(id)
                .orElseThrow(() -> new InternshipNotFoundException(id.toString()));
    }

    private void assertStatus(InternshipAgreement internship, InternshipStatus required, String action) {
        if (internship.getStatus() != required) {
            throw new InvalidInternshipStatusException(
                    "L'" + action + " requiert le statut " + required
                    + ", statut actuel : " + internship.getStatus());
        }
    }
}
