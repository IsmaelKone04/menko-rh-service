package com.menko.rh.domain.exception;

public final class InvalidDisciplinaryStatusException extends DomainException {

    public InvalidDisciplinaryStatusException(String currentStatus, String targetStatus) {
        super("INVALID_DISCIPLINARY_STATUS_TRANSITION",
                "Transition de statut disciplinaire invalide : " + currentStatus + " -> " + targetStatus);
    }
}
