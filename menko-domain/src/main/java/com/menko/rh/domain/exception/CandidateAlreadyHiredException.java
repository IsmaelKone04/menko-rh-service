package com.menko.rh.domain.exception;

public final class CandidateAlreadyHiredException extends DomainException {
    public CandidateAlreadyHiredException(String id) {
        super("CANDIDATE_ALREADY_HIRED", "Le candidat a déjà été recruté : " + id);
    }
}
