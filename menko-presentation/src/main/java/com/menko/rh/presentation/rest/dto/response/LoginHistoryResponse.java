package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class LoginHistoryResponse {
    private final UUID id;
    private final boolean success;
    private final String failureReason;
    private final String ipAddress;
    private final String userAgent;
    private final String countryCode;
    private final String city;
    private final LocalDateTime createdAt;
}
