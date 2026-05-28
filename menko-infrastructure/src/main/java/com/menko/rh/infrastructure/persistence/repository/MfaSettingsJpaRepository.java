package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.MfaSettingsJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MfaSettingsJpaRepository extends JpaRepository<MfaSettingsJpaEntity, UUID> {

    Optional<MfaSettingsJpaEntity> findByUserId(UUID userId);
}
