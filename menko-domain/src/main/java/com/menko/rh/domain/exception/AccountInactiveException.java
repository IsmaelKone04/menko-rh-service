package com.menko.rh.domain.exception;

public final class AccountInactiveException extends DomainException {

    public AccountInactiveException() {
        super("ACCOUNT_INACTIVE", "Ce compte est désactivé");
    }
}
