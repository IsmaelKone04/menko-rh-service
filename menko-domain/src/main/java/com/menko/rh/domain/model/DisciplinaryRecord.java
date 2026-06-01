package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class DisciplinaryRecord {

    private final UUID                    id;
    private final UUID                    employeeId;
    private final UUID                    filialeId;
    private final UUID                    typeId;
    private final String                  description;
    private final LocalDate               incidentDate;
    private final LocalDate               notificationDate;
    private final DisciplinaryRecordStatus status;
    private final UUID                    createdBy;
    private final UUID                    rhValidatedBy;
    private final LocalDateTime           rhValidatedAt;
    private final UUID                    directionValidatedBy;
    private final LocalDateTime           directionValidatedAt;
    private final List<DisciplinaryAttachment> attachments;
    private final LocalDateTime           createdAt;
    private final LocalDateTime           updatedAt;
}
