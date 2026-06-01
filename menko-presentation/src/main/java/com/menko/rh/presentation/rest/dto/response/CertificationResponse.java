package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class CertificationResponse {
    private UUID id;
    private UUID employeeId;
    private String name;
    private String issuer;
    private LocalDate obtainedDate;
    private LocalDate expiryDate;
    private UUID sessionId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
