package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.CandidateAlreadyHiredException;
import com.menko.rh.domain.exception.CandidateNotFoundException;
import com.menko.rh.domain.exception.InvalidCandidateStatusException;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.CandidateUseCase;
import com.menko.rh.domain.port.out.CandidateRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CandidateUseCaseImpl implements CandidateUseCase {

    private static final Set<CandidateStatus> TERMINAL_STATUSES =
            Set.of(CandidateStatus.HIRED, CandidateStatus.REJECTED, CandidateStatus.WITHDRAWN);

    private final CandidateRepository repository;

    @Override
    public Candidate createCandidate(CreateCandidateCommand cmd) {
        Candidate candidate = Candidate.builder()
                .id(UUID.randomUUID())
                .jobPostingId(cmd.jobPostingId())
                .filialeId(cmd.filialeId())
                .firstName(cmd.firstName())
                .lastName(cmd.lastName())
                .email(cmd.email())
                .phone(cmd.phone())
                .cvPath(cmd.cvPath())
                .source(cmd.source() != null ? cmd.source() : CandidateSource.SPONTANEOUS)
                .status(CandidateStatus.APPLIED)
                .inTalentPool(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        return repository.save(candidate);
    }

    @Override
    public Candidate updateCandidate(UUID id, UUID filialeId, UpdateCandidateCommand cmd) {
        Candidate existing = findOrThrow(id, filialeId);
        return repository.save(existing.toBuilder()
                .firstName(cmd.firstName())
                .lastName(cmd.lastName())
                .phone(cmd.phone())
                .cvPath(cmd.cvPath())
                .score(cmd.score())
                .notes(cmd.notes())
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public Candidate advanceStatus(UUID id, UUID filialeId, CandidateStatus newStatus) {
        Candidate existing = findOrThrow(id, filialeId);
        if (TERMINAL_STATUSES.contains(existing.getStatus())) {
            throw new InvalidCandidateStatusException(
                    "Impossible de modifier le statut d'un candidat " + existing.getStatus());
        }
        if (existing.getStatus() == CandidateStatus.HIRED) {
            throw new CandidateAlreadyHiredException(id.toString());
        }
        return repository.save(existing.toBuilder()
                .status(newStatus)
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public Candidate moveToTalentPool(UUID id, UUID filialeId) {
        Candidate existing = findOrThrow(id, filialeId);
        return repository.save(existing.toBuilder()
                .inTalentPool(true)
                .status(CandidateStatus.REJECTED)
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public Candidate convertToEmployee(UUID id, UUID filialeId, UUID employeeId) {
        Candidate existing = findOrThrow(id, filialeId);
        if (existing.getStatus() != CandidateStatus.OFFER) {
            throw new InvalidCandidateStatusException(
                    "La conversion en employé requiert le statut OFFER, statut actuel : " + existing.getStatus());
        }
        return repository.save(existing.toBuilder()
                .status(CandidateStatus.HIRED)
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public Candidate getById(UUID id, UUID filialeId) {
        return findOrThrow(id, filialeId);
    }

    @Override
    public PagedResult<Candidate> listByFiliale(UUID filialeId, CandidateFilter filter, int page, int size) {
        return repository.findByFilialeId(filialeId, filter.jobPostingId(), filter.status(),
                filter.source(), filter.inTalentPool(), filter.search(), page, size);
    }

    @Override
    public PagedResult<Candidate> listTalentPool(UUID filialeId, int page, int size) {
        return repository.findByFilialeId(filialeId, null, null, null, true, null, page, size);
    }

    private Candidate findOrThrow(UUID id, UUID filialeId) {
        return repository.findByIdAndFilialeId(id, filialeId)
                .orElseThrow(() -> new CandidateNotFoundException(id.toString()));
    }
}
