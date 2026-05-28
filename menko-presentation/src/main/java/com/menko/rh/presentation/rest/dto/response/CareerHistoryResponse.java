package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.CareerChangeType;
import com.menko.rh.domain.model.ContractType;
import com.menko.rh.domain.model.EmploymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class CareerHistoryResponse {
    private final UUID id;
    private final UUID employeeId;
    private final CareerChangeType changeType;
    private final LocalDate effectiveDate;

    private final UUID filialeFromId;
    private final UUID departmentFromId;
    private final UUID positionFromId;
    private final ContractType contractTypeFrom;
    private final EmploymentStatus employmentStatusFrom;
    private final BigDecimal salaryFrom;

    private final UUID filialeToId;
    private final UUID departmentToId;
    private final UUID positionToId;
    private final ContractType contractTypeTo;
    private final EmploymentStatus employmentStatusTo;
    private final BigDecimal salaryTo;

    private final String notes;
    private final UUID approvedBy;
    private final LocalDateTime createdAt;
}
