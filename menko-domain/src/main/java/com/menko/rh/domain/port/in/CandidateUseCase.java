package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.Candidate;
import com.menko.rh.domain.model.CandidateSource;
import com.menko.rh.domain.model.CandidateStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.UUID;

public interface CandidateUseCase {

    record CreateCandidateCommand(
            UUID jobPostingId,
            UUID filialeId,
            String firstName,
            String lastName,
            String email,
            String phone,
            String cvPath,
            CandidateSource source) {}

    record UpdateCandidateCommand(
            String firstName,
            String lastName,
            String phone,
            String cvPath,
            Integer score,
            String notes) {}

    record CandidateFilter(
            UUID jobPostingId,
            CandidateStatus status,
            CandidateSource source,
            Boolean inTalentPool,
            String search) {}

    Candidate createCandidate(CreateCandidateCommand command);
    Candidate updateCandidate(UUID id, UUID filialeId, UpdateCandidateCommand command);
    Candidate advanceStatus(UUID id, UUID filialeId, CandidateStatus newStatus);
    Candidate moveToTalentPool(UUID id, UUID filialeId);
    Candidate convertToEmployee(UUID id, UUID filialeId, UUID employeeId);
    Candidate getById(UUID id, UUID filialeId);
    PagedResult<Candidate> listByFiliale(UUID filialeId, CandidateFilter filter, int page, int size);
    PagedResult<Candidate> listTalentPool(UUID filialeId, int page, int size);
}
