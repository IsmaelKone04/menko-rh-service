package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class MfaSettings {

    private final UUID id;
    private final UUID userId;
    private String totpSecret;
    private boolean enabled;
    private List<String> backupCodes;
    private LocalDateTime enrolledAt;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public void enable(String totpSecret, List<String> backupCodes) {
        this.totpSecret = totpSecret;
        this.backupCodes = backupCodes;
        this.enabled = true;
        this.enrolledAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void disable() {
        this.enabled = false;
        this.totpSecret = null;
        this.backupCodes = null;
        this.enrolledAt = null;
        this.updatedAt = LocalDateTime.now();
    }
}
