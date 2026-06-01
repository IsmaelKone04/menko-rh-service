package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class Interview {

    private final UUID                    id;
    private final UUID                    candidateId;
    private final UUID                    filialeId;
    private final UUID                    interviewerId;
    private final LocalDateTime           scheduledAt;
    private final InterviewType           type;
    private final InterviewStatus         status;
    private final String                  location;
    private final String                  notes;
    private final List<InterviewFeedback> feedbacks;
    private final LocalDateTime           createdAt;
    private final LocalDateTime           updatedAt;
}
