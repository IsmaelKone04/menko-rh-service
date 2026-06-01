package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.ContractType;
import com.menko.rh.domain.model.JobPostingStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class JobPostingResponse {
    private UUID            id;
    private UUID            filialeId;
    private UUID            departmentId;
    private UUID            positionId;
    private String          title;
    private String          description;
    private String          requirements;
    private ContractType    contractType;
    private JobPostingStatus status;
    private LocalDateTime   publishedAt;
    private LocalDateTime   closedAt;
    private UUID            createdBy;
    private LocalDateTime   createdAt;
    private LocalDateTime   updatedAt;
}
