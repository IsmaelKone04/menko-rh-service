package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.InternshipRecommendation;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record EvaluateInternshipRequest(
        @NotNull LocalDate evaluationDate,
        @Min(1) @Max(5) int technicalRating,
        @Min(1) @Max(5) int professionalRating,
        @Min(1) @Max(5) int overallRating,
        String strengths,
        String improvements,
        String comments,
        @NotNull InternshipRecommendation recommendation
) {}
