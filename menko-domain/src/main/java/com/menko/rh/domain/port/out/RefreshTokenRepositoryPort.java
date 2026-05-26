package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.RefreshToken;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepositoryPort {

    RefreshToken save(RefreshToken token);

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    List<RefreshToken> findActiveByUserId(UUID userId);

    List<RefreshToken> findByFamilyId(UUID familyId);

    void revokeAllByUserId(UUID userId);

    void revokeAllByFamilyId(UUID familyId);

    void deleteExpired();
}
