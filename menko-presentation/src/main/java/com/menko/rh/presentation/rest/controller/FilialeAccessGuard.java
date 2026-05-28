package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.exception.PermissionDeniedException;
import com.menko.rh.domain.model.User;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class FilialeAccessGuard {

    public void assertAccess(UUID requestedFilialeId, User currentUser) {
        if (currentUser.getFilialeId() != null && !requestedFilialeId.equals(currentUser.getFilialeId())) {
            throw new PermissionDeniedException("filiale " + requestedFilialeId);
        }
    }
}
