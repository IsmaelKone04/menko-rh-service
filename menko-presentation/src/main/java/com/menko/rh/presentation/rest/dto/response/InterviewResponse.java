package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.InterviewStatus;
import com.menko.rh.domain.model.InterviewType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class InterviewResponse {
    private UUID            id;
    private UUID            candidateId;
    private UUID            filialeId;
    private UUID            interviewerId;
    private LocalDateTime   scheduledAt;
    private InterviewType   type;
    private InterviewStatus status;
    private String          location;
    private String          notes;
    private LocalDateTime   createdAt;
    private LocalDateTime   updatedAt;
}
