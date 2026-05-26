package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class SessionResponse {
    private final UUID id;
    private final String deviceInfo;
    private final String ipAddress;
    private final LocalDateTime createdAt;
    private final LocalDateTime expiresAt;
}
