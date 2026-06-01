package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class JobPosting {

    private final UUID              id;
    private final UUID              filialeId;
    private final UUID              departmentId;
    private final UUID              positionId;
    private final String            title;
    private final String            description;
    private final String            requirements;
    private final ContractType      contractType;
    private final JobPostingStatus  status;
    private final LocalDateTime     publishedAt;
    private final LocalDateTime     closedAt;
    private final UUID              createdBy;
    private final LocalDateTime     createdAt;
    private final LocalDateTime     updatedAt;
}
