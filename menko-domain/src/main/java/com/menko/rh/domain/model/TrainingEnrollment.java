package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class TrainingEnrollment {

    private final UUID             id;
    private final UUID             sessionId;
    private final UUID             employeeId;
    private final EnrollmentStatus status;
    private final LocalDate        completionDate;
    private final BigDecimal       score;
    private final LocalDateTime    createdAt;
    private final LocalDateTime    updatedAt;
}
