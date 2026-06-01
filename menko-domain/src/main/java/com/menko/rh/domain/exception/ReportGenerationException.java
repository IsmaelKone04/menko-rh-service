package com.menko.rh.domain.exception;

public final class ReportGenerationException extends DomainException {

    public ReportGenerationException(String message) {
        super("REPORT_GENERATION_ERROR", message);
    }

    public ReportGenerationException(String message, Throwable cause) {
        super("REPORT_GENERATION_ERROR", message, cause);
    }
}
