package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.NotificationJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface NotificationJpaRepository extends JpaRepository<NotificationJpaEntity, UUID> {
    Page<NotificationJpaEntity> findByRecipientId(UUID recipientId, Pageable pageable);
    Page<NotificationJpaEntity> findByRecipientIdAndRead(UUID recipientId, boolean read, Pageable pageable);
    long countByRecipientIdAndRead(UUID recipientId, boolean read);

    @Modifying
    @Query("UPDATE NotificationJpaEntity n SET n.read = true, n.readAt = CURRENT_TIMESTAMP WHERE n.recipientId = :recipientId AND n.read = false")
    void markAllAsRead(UUID recipientId);
}
