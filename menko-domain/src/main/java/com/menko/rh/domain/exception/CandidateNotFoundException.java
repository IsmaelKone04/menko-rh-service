package com.menko.rh.domain.exception;

public final class CandidateNotFoundException extends DomainException {
    public CandidateNotFoundException(String id) {
        super("CANDIDATE_NOT_FOUND", "Candidat introuvable : " + id);
    }
}
