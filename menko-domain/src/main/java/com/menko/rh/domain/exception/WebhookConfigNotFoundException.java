package com.menko.rh.domain.exception;

public final class WebhookConfigNotFoundException extends DomainException {
    public WebhookConfigNotFoundException(String id) {
        super("WEBHOOK_CONFIG_NOT_FOUND", "Configuration webhook introuvable : " + id);
    }
}
