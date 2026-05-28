package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.MfaSettings;
import com.menko.rh.domain.port.out.MfaSettingsRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.MfaSettingsJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.MfaSettingsJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MfaSettingsRepositoryAdapter implements MfaSettingsRepositoryPort {

    private final MfaSettingsJpaRepository jpaRepository;

    @Override
    public MfaSettings save(MfaSettings settings) {
        return toDomain(jpaRepository.save(toEntity(settings)));
    }

    @Override
    public Optional<MfaSettings> findByUserId(UUID userId) {
        return jpaRepository.findByUserId(userId).map(this::toDomain);
    }

    private MfaSettings toDomain(MfaSettingsJpaEntity e) {
        return MfaSettings.builder()
                .id(e.getId())
                .userId(e.getUserId())
                .totpSecret(e.getTotpSecret())
                .enabled(e.isEnabled())
                .backupCodes(e.getBackupCodes())
                .enrolledAt(e.getEnrolledAt())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private MfaSettingsJpaEntity toEntity(MfaSettings m) {
        return MfaSettingsJpaEntity.builder()
                .id(m.getId() != null ? m.getId() : UUID.randomUUID())
                .userId(m.getUserId())
                .totpSecret(m.getTotpSecret())
                .enabled(m.isEnabled())
                .backupCodes(m.getBackupCodes())
                .enrolledAt(m.getEnrolledAt())
                .build();
    }
}
