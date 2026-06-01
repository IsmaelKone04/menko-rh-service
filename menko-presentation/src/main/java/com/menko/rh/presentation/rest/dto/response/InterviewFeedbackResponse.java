package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.InterviewRecommendation;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class InterviewFeedbackResponse {
    private UUID                  id;
    private UUID                  interviewId;
    private UUID                  interviewerId;
    private int                   rating;
    private String                strengths;
    private String                weaknesses;
    private InterviewRecommendation recommendation;
    private String                notes;
    private LocalDateTime         createdAt;
}
