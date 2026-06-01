package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.EnrollmentStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class TrainingEnrollmentResponse {
    private UUID id;
    private UUID sessionId;
    private UUID employeeId;
    private EnrollmentStatus status;
    private LocalDate completionDate;
    private BigDecimal score;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
