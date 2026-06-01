package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class Objective {

    private final UUID            id;
    private final UUID            employeeId;
    private final UUID            filialeId;
    private final String          title;
    private final String          description;
    private final LocalDate       targetDate;
    private final ObjectiveStatus status;
    private final UUID            createdBy;
    private final List<ObjectiveProgress> progressHistory;
    private final LocalDateTime   managerValidatedAt;
    private final LocalDateTime   createdAt;
    private final LocalDateTime   updatedAt;
}
