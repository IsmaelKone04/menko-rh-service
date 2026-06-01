package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.Notification;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository {
    Notification save(Notification notification);
    Optional<Notification> findById(UUID id);
    PagedResult<Notification> findByRecipient(UUID recipientId, boolean unreadOnly, int page, int size);
    long countUnread(UUID recipientId);
    void markAllAsRead(UUID recipientId);
    void delete(UUID id);
}
