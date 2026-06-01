package com.menko.rh.domain.exception;

public final class NotificationTemplateNotFoundException extends DomainException {
    public NotificationTemplateNotFoundException(String id) {
        super("NOTIFICATION_TEMPLATE_NOT_FOUND", "Template de notification introuvable : " + id);
    }
}
