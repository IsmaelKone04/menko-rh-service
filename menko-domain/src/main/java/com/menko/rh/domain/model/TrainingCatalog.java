package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class TrainingCatalog {

    private final UUID         id;
    private final String       title;
    private final String       description;
    private final TrainingType type;
    private final int          durationHours;
    private final BigDecimal   cost;
    private final String       provider;
    private final UUID         filialeId;
    private final boolean      active;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
}
