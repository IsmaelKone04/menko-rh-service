package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.LeaveRequestStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class LeaveRequestResponse {
    private final UUID               id;
    private final UUID               employeeId;
    private final UUID               filialeId;
    private final UUID               leaveTypeId;
    private final LocalDate          startDate;
    private final LocalDate          endDate;
    private final BigDecimal         daysCount;
    private final boolean            halfDay;
    private final String             halfDayPeriod;
    private final String             reason;
    private final LeaveRequestStatus status;
    private final UUID               managerId;
    private final String             managerComment;
    private final LocalDateTime      managerValidatedAt;
    private final UUID               rhId;
    private final String             rhComment;
    private final LocalDateTime      rhValidatedAt;
    private final String             attachmentPath;
    private final UUID               createdBy;
    private final LocalDateTime      createdAt;
    private final LocalDateTime      updatedAt;
}
