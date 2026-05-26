package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.PasswordResetToken;
import com.menko.rh.domain.port.out.PasswordResetTokenRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.PasswordResetTokenJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.PasswordResetTokenJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PasswordResetTokenRepositoryAdapter implements PasswordResetTokenRepositoryPort {

    private final PasswordResetTokenJpaRepository jpaRepository;

    @Override
    public PasswordResetToken save(PasswordResetToken token) {
        return toDomain(jpaRepository.save(toEntity(token)));
    }

    @Override
    public Optional<PasswordResetToken> findByTokenHash(String tokenHash) {
        return jpaRepository.findByTokenHash(tokenHash).map(this::toDomain);
    }

    @Override
    public void invalidateAllByUserId(UUID userId) {
        jpaRepository.invalidateAllByUserId(userId);
    }

    private PasswordResetToken toDomain(PasswordResetTokenJpaEntity e) {
        return PasswordResetToken.builder()
                .id(e.getId())
                .tokenHash(e.getTokenHash())
                .userId(e.getUserId())
                .expiresAt(e.getExpiresAt())
                .used(e.isUsed())
                .usedAt(e.getUsedAt())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private PasswordResetTokenJpaEntity toEntity(PasswordResetToken t) {
        return PasswordResetTokenJpaEntity.builder()
                .id(t.getId())
                .tokenHash(t.getTokenHash())
                .userId(t.getUserId())
                .expiresAt(t.getExpiresAt())
                .used(t.isUsed())
                .usedAt(t.getUsedAt())
                .build();
    }
}
