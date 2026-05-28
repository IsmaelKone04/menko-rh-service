package com.menko.rh.domain.exception;

public final class InvalidContractException extends DomainException {

    public InvalidContractException(String message) {
        super("INVALID_CONTRACT", message);
    }
}
