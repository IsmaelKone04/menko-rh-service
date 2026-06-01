package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.Notification;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.UUID;

public interface NotificationUseCase {

    Notification createNotification(CreateNotificationCommand command);

    Notification markAsRead(UUID notificationId, UUID recipientId);

    void markAllAsRead(UUID recipientId);

    PagedResult<Notification> listByUser(UUID recipientId, boolean unreadOnly, int page, int size);

    long countUnread(UUID recipientId);

    void deleteNotification(UUID notificationId, UUID recipientId);

    record CreateNotificationCommand(
            UUID   recipientId,
            UUID   filialeId,
            String type,
            String title,
            String body,
            String referenceType,
            UUID   referenceId
    ) {}
}
