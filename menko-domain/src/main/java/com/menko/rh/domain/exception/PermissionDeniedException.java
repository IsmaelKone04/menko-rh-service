package com.menko.rh.domain.exception;

public final class PermissionDeniedException extends DomainException {

    public PermissionDeniedException() {
        super("PERMISSION_DENIED", "Vous n'avez pas les droits nécessaires pour cette action");
    }

    public PermissionDeniedException(String resource) {
        super("PERMISSION_DENIED", "Accès refusé à la ressource : " + resource);
    }
}
