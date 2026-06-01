package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.NotificationNotFoundException;
import com.menko.rh.domain.model.Notification;
import com.menko.rh.domain.port.in.NotificationUseCase;
import com.menko.rh.domain.port.out.NotificationRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationUseCaseImpl implements NotificationUseCase {

    private final NotificationRepository notificationRepository;

    @Override
    public Notification createNotification(CreateNotificationCommand command) {
        Notification notification = Notification.builder()
                .id(UUID.randomUUID())
                .recipientId(command.recipientId())
                .filialeId(command.filialeId())
                .type(command.type())
                .title(command.title())
                .body(command.body())
                .read(false)
                .referenceType(command.referenceType())
                .referenceId(command.referenceId())
                .createdAt(Instant.now())
                .build();
        return notificationRepository.save(notification);
    }

    @Override
    public Notification markAsRead(UUID notificationId, UUID recipientId) {
        Notification notification = notificationRepository.findById(notificationId)
                .filter(n -> n.getRecipientId().equals(recipientId))
                .orElseThrow(() -> new NotificationNotFoundException(notificationId.toString()));
        if (notification.isRead()) return notification;
        Notification updated = notification.toBuilder()
                .read(true)
                .readAt(Instant.now())
                .build();
        return notificationRepository.save(updated);
    }

    @Override
    public void markAllAsRead(UUID recipientId) {
        notificationRepository.markAllAsRead(recipientId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<Notification> listByUser(UUID recipientId, boolean unreadOnly, int page, int size) {
        return notificationRepository.findByRecipient(recipientId, unreadOnly, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnread(UUID recipientId) {
        return notificationRepository.countUnread(recipientId);
    }

    @Override
    public void deleteNotification(UUID notificationId, UUID recipientId) {
        notificationRepository.findById(notificationId)
                .filter(n -> n.getRecipientId().equals(recipientId))
                .orElseThrow(() -> new NotificationNotFoundException(notificationId.toString()));
        notificationRepository.delete(notificationId);
    }
}
