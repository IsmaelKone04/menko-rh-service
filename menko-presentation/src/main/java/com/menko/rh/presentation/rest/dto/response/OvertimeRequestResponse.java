package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.OvertimeStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class OvertimeRequestResponse {
    private final UUID          id;
    private final UUID          employeeId;
    private final UUID          filialeId;
    private final LocalDate     date;
    private final BigDecimal    plannedHours;
    private final BigDecimal    actualHours;
    private final String        reason;
    private final OvertimeStatus status;
    private final UUID          managerId;
    private final String        managerComment;
    private final LocalDateTime validatedAt;
    private final UUID          createdBy;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
}
