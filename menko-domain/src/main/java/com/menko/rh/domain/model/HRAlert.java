package com.menko.rh.domain.model;

import java.time.LocalDate;
import java.util.UUID;

public record HRAlert(
        String alertType,
        String severity,
        String message,
        UUID entityId,
        String entityType,
        LocalDate dueDate
) {}
