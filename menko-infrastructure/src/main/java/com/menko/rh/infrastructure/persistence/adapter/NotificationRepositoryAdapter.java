package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.Notification;
import com.menko.rh.domain.port.out.NotificationRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.NotificationJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.NotificationJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class NotificationRepositoryAdapter implements NotificationRepository {

    private final NotificationJpaRepository jpaRepository;

    @Override
    public Notification save(Notification notification) {
        return toDomain(jpaRepository.save(toEntity(notification)));
    }

    @Override
    public Optional<Notification> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public PagedResult<Notification> findByRecipient(UUID recipientId, boolean unreadOnly, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<NotificationJpaEntity> result = unreadOnly
                ? jpaRepository.findByRecipientIdAndRead(recipientId, false, pageable)
                : jpaRepository.findByRecipientId(recipientId, pageable);
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public long countUnread(UUID recipientId) {
        return jpaRepository.countByRecipientIdAndRead(recipientId, false);
    }

    @Override
    public void markAllAsRead(UUID recipientId) {
        jpaRepository.markAllAsRead(recipientId);
    }

    @Override
    public void delete(UUID id) {
        jpaRepository.deleteById(id);
    }

    private Notification toDomain(NotificationJpaEntity e) {
        return Notification.builder()
                .id(e.getId())
                .recipientId(e.getRecipientId())
                .filialeId(e.getFilialeId())
                .type(e.getType())
                .title(e.getTitle())
                .body(e.getBody())
                .read(e.isRead())
                .readAt(e.getReadAt())
                .referenceType(e.getReferenceType())
                .referenceId(e.getReferenceId())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private NotificationJpaEntity toEntity(Notification n) {
        return NotificationJpaEntity.builder()
                .id(n.getId())
                .recipientId(n.getRecipientId())
                .filialeId(n.getFilialeId())
                .type(n.getType())
                .title(n.getTitle())
                .body(n.getBody())
                .read(n.isRead())
                .readAt(n.getReadAt())
                .referenceType(n.getReferenceType())
                .referenceId(n.getReferenceId())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
