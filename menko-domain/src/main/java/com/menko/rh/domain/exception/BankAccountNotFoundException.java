package com.menko.rh.domain.exception;

public final class BankAccountNotFoundException extends DomainException {

    public BankAccountNotFoundException(String identifier) {
        super("BANK_ACCOUNT_NOT_FOUND", "Compte bancaire introuvable : " + identifier);
    }
}
