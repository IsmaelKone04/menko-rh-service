package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class ObjectiveProgressResponse {
    private UUID id;
    private UUID objectiveId;
    private String note;
    private int progressPct;
    private UUID notedBy;
    private LocalDateTime notedAt;
}
