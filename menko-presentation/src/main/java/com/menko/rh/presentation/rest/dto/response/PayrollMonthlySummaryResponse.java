package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
public class PayrollMonthlySummaryResponse {
    private final UUID filialeId;
    private final int year;
    private final int month;
    private final BigDecimal totalBonuses;
    private final BigDecimal totalDeductions;
    private final BigDecimal totalAdvances;
    private final BigDecimal totalAllowances;
    private final BigDecimal totalOther;
    private final long elementCount;
    private final long employeeCount;
}
