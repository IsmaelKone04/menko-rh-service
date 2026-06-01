package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.Candidate;
import com.menko.rh.domain.model.CandidateSource;
import com.menko.rh.domain.model.CandidateStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.Optional;
import java.util.UUID;

public interface CandidateRepository {

    Candidate save(Candidate candidate);
    Optional<Candidate> findById(UUID id);
    Optional<Candidate> findByIdAndFilialeId(UUID id, UUID filialeId);
    Optional<Candidate> findByEmailAndFilialeId(String email, UUID filialeId);
    PagedResult<Candidate> findByFilialeId(UUID filialeId, UUID jobPostingId, CandidateStatus status,
                                            CandidateSource source, Boolean inTalentPool, String search,
                                            int page, int size);
}
