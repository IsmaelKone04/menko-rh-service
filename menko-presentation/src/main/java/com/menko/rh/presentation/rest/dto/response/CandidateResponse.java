package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.CandidateSource;
import com.menko.rh.domain.model.CandidateStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class CandidateResponse {
    private UUID            id;
    private UUID            jobPostingId;
    private UUID            filialeId;
    private String          firstName;
    private String          lastName;
    private String          email;
    private String          phone;
    private String          cvPath;
    private CandidateSource source;
    private CandidateStatus status;
    private Integer         score;
    private String          notes;
    private boolean         inTalentPool;
    private LocalDateTime   createdAt;
    private LocalDateTime   updatedAt;
}
