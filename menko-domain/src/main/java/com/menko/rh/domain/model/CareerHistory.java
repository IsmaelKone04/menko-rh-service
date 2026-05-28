package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class CareerHistory {

    private final UUID id;
    private final UUID employeeId;
    private final CareerChangeType changeType;
    private final LocalDate effectiveDate;

    // From (null on HIRE)
    private final UUID filialeFromId;
    private final UUID departmentFromId;
    private final UUID positionFromId;
    private final ContractType contractTypeFrom;
    private final EmploymentStatus employmentStatusFrom;
    private final BigDecimal salaryFrom;

    // To
    private final UUID filialeToId;
    private final UUID departmentToId;
    private final UUID positionToId;
    private final ContractType contractTypeTo;
    private final EmploymentStatus employmentStatusTo;
    private final BigDecimal salaryTo;

    private final String notes;
    private final UUID approvedBy;
    private final LocalDateTime createdAt;
    private final UUID createdBy;
}
