package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class LeaveBalance {

    private final UUID          id;
    private final UUID          employeeId;
    private final UUID          leaveTypeId;
    private final int           year;
    private final BigDecimal    totalDays;
    private final BigDecimal    usedDays;
    private final BigDecimal    pendingDays;
    private final LocalDateTime updatedAt;
}
