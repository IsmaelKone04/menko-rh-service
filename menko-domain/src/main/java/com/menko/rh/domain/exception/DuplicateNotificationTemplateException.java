package com.menko.rh.domain.exception;

public final class DuplicateNotificationTemplateException extends DomainException {
    public DuplicateNotificationTemplateException(String eventType) {
        super("DUPLICATE_NOTIFICATION_TEMPLATE", "Un template existe déjà pour l'événement : " + eventType);
    }
}
