package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class Position {

    private final UUID id;
    private final UUID filialeId;
    private final UUID departmentId;
    private final String title;
    private final String code;
    private final String description;
    private final String responsibilities;
    private final String requiredQualifications;
    private final int level;
    private final BigDecimal minSalary;
    private final BigDecimal maxSalary;
    private boolean active;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private final UUID createdBy;
    private UUID updatedBy;

    public boolean isWithinSalaryRange(BigDecimal salary) {
        if (salary == null) return true;
        if (minSalary != null && salary.compareTo(minSalary) < 0) return false;
        if (maxSalary != null && salary.compareTo(maxSalary) > 0) return false;
        return true;
    }

    public void activate(UUID updatedByUserId) {
        this.active = true;
        this.updatedBy = updatedByUserId;
        this.updatedAt = LocalDateTime.now();
    }

    public void deactivate(UUID updatedByUserId) {
        this.active = false;
        this.updatedBy = updatedByUserId;
        this.updatedAt = LocalDateTime.now();
    }
}
