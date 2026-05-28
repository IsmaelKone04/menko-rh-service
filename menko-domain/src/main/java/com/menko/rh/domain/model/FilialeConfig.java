package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class FilialeConfig {

    private final UUID id;
    private final UUID filialeId;
    private String matriculePrefix;
    private String matriculeFormat;
    private int maxLeaveDays;
    private int lockAfterAttempts;
    private int autoUnlockMinutes;
    private String timezone;
    private String currency;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
