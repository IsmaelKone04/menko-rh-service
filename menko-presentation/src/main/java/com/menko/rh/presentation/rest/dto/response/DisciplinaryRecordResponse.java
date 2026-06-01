package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.DisciplinaryRecordStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class DisciplinaryRecordResponse {
    private UUID id;
    private UUID employeeId;
    private UUID filialeId;
    private UUID typeId;
    private String description;
    private LocalDate incidentDate;
    private LocalDate notificationDate;
    private DisciplinaryRecordStatus status;
    private UUID createdBy;
    private UUID rhValidatedBy;
    private LocalDateTime rhValidatedAt;
    private UUID directionValidatedBy;
    private LocalDateTime directionValidatedAt;
    private List<DisciplinaryAttachmentResponse> attachments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
