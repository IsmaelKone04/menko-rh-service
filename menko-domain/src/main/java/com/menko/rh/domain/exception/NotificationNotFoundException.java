package com.menko.rh.domain.exception;

public final class NotificationNotFoundException extends DomainException {
    public NotificationNotFoundException(String id) {
        super("NOTIFICATION_NOT_FOUND", "Notification introuvable : " + id);
    }
}
