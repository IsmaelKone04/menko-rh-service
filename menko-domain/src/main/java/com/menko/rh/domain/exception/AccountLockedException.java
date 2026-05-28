package com.menko.rh.domain.exception;

import java.time.LocalDateTime;

public final class AccountLockedException extends DomainException {

    private final LocalDateTime lockedUntil;

    public AccountLockedException(LocalDateTime lockedUntil) {
        super("ACCOUNT_LOCKED",
              "Compte verrouillé jusqu'à " + lockedUntil + ". Trop de tentatives échouées.");
        this.lockedUntil = lockedUntil;
    }

    public LocalDateTime getLockedUntil() {
        return lockedUntil;
    }
}
