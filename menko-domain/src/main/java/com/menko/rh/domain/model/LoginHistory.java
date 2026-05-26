package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class LoginHistory {

    private final UUID id;
    private final UUID userId;
    private final String emailAttempted;
    private final boolean success;
    private final String failureReason;
    private final String ipAddress;
    private final String userAgent;
    private final String countryCode;
    private final String city;
    private final LocalDateTime createdAt;
}
