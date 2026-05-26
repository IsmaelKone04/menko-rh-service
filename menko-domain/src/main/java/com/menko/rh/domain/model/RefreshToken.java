package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class RefreshToken {

    private final UUID id;
    private final String tokenHash;
    private final UUID familyId;
    private final UUID userId;
    private final LocalDateTime expiresAt;
    private boolean revoked;
    private LocalDateTime revokedAt;
    private UUID replacedBy;
    private final String deviceInfo;
    private final String ipAddress;
    private final LocalDateTime createdAt;

    public boolean isExpired() {
        return expiresAt.isBefore(LocalDateTime.now());
    }

    public boolean isValid() {
        return !revoked && !isExpired();
    }

    public void revoke() {
        this.revoked = true;
        this.revokedAt = LocalDateTime.now();
    }
}
