package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.ObjectiveStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class ObjectiveResponse {
    private UUID id;
    private UUID employeeId;
    private UUID filialeId;
    private String title;
    private String description;
    private LocalDate targetDate;
    private ObjectiveStatus status;
    private UUID createdBy;
    private List<ObjectiveProgressResponse> progressHistory;
    private LocalDateTime managerValidatedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
