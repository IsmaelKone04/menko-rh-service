package com.menko.rh.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PayrollElement(
        UUID id,
        UUID employeeId,
        UUID filialeId,
        int year,
        int month,
        PayrollElementType elementType,
        String label,
        BigDecimal amount,
        String description,
        UUID createdBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
