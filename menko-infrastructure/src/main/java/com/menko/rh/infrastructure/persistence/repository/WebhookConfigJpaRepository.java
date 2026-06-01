package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.WebhookConfigJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WebhookConfigJpaRepository extends JpaRepository<WebhookConfigJpaEntity, UUID> {
    List<WebhookConfigJpaEntity> findByFilialeId(UUID filialeId);
}
