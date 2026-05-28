package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.RefreshToken;
import com.menko.rh.domain.port.out.RefreshTokenRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.RefreshTokenJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.RefreshTokenJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepositoryPort {

    private final RefreshTokenJpaRepository jpaRepository;

    @Override
    public RefreshToken save(RefreshToken token) {
        return toDomain(jpaRepository.save(toEntity(token)));
    }

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return jpaRepository.findByTokenHash(tokenHash).map(this::toDomain);
    }

    @Override
    public List<RefreshToken> findActiveByUserId(UUID userId) {
        return jpaRepository.findByUserIdAndRevokedFalseAndExpiresAtAfter(userId, LocalDateTime.now())
                .stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<RefreshToken> findByFamilyId(UUID familyId) {
        return jpaRepository.findByFamilyId(familyId)
                .stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public void revokeAllByUserId(UUID userId) {
        jpaRepository.revokeAllByUserId(userId, LocalDateTime.now());
    }

    @Override
    public void revokeAllByFamilyId(UUID familyId) {
        jpaRepository.revokeAllByFamilyId(familyId, LocalDateTime.now());
    }

    @Override
    public void deleteExpired() {
        jpaRepository.deleteExpiredTokens(LocalDateTime.now());
    }

    private RefreshToken toDomain(RefreshTokenJpaEntity e) {
        return RefreshToken.builder()
                .id(e.getId())
                .tokenHash(e.getTokenHash())
                .familyId(e.getFamilyId())
                .userId(e.getUserId())
                .expiresAt(e.getExpiresAt())
                .revoked(e.isRevoked())
                .revokedAt(e.getRevokedAt())
                .replacedBy(e.getReplacedBy())
                .deviceInfo(e.getDeviceInfo())
                .ipAddress(e.getIpAddress())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private RefreshTokenJpaEntity toEntity(RefreshToken t) {
        return RefreshTokenJpaEntity.builder()
                .id(t.getId())
                .tokenHash(t.getTokenHash())
                .familyId(t.getFamilyId())
                .userId(t.getUserId())
                .expiresAt(t.getExpiresAt())
                .revoked(t.isRevoked())
                .revokedAt(t.getRevokedAt())
                .replacedBy(t.getReplacedBy())
                .deviceInfo(t.getDeviceInfo())
                .ipAddress(t.getIpAddress())
                .build();
    }
}
