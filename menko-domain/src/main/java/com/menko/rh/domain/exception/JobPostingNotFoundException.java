package com.menko.rh.domain.exception;

public final class JobPostingNotFoundException extends DomainException {
    public JobPostingNotFoundException(String id) {
        super("JOB_POSTING_NOT_FOUND", "Offre de poste introuvable : " + id);
    }
}
