package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class Certification {

    private final UUID        id;
    private final UUID        employeeId;
    private final String      name;
    private final String      issuer;
    private final LocalDate   obtainedDate;
    private final LocalDate   expiryDate;
    private final UUID        sessionId;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
}
