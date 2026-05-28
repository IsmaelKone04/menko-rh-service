package com.menko.rh.domain.exception;

public final class DocumentUploadException extends DomainException {

    public DocumentUploadException(String message) {
        super("DOCUMENT_UPLOAD_FAILED", message);
    }
}
