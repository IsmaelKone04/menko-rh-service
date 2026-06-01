package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.WebhookDeliveryLogJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WebhookDeliveryLogJpaRepository extends JpaRepository<WebhookDeliveryLogJpaEntity, UUID> {
    Page<WebhookDeliveryLogJpaEntity> findByWebhookConfigId(UUID webhookConfigId, Pageable pageable);
}
