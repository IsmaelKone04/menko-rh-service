package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.InterviewRecommendation;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SubmitInterviewFeedbackRequest(
        @Min(1) @Max(5) int rating,
        String strengths,
        String weaknesses,
        @NotNull InterviewRecommendation recommendation,
        String notes
) {}
