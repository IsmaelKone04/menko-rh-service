package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.PayrollElementType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class PayrollElementResponse {
    private final UUID id;
    private final UUID employeeId;
    private final UUID filialeId;
    private final int year;
    private final int month;
    private final PayrollElementType elementType;
    private final String label;
    private final BigDecimal amount;
    private final String description;
    private final UUID createdBy;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
}
