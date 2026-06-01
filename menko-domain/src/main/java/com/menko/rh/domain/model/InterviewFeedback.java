package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class InterviewFeedback {

    private final UUID                  id;
    private final UUID                  interviewId;
    private final UUID                  interviewerId;
    private final int                   rating;
    private final String                strengths;
    private final String                weaknesses;
    private final InterviewRecommendation recommendation;
    private final String                notes;
    private final LocalDateTime         createdAt;
}
