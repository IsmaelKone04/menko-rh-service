package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.InternshipRecommendation;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class InternshipEvaluationResponse {
    private UUID                    id;
    private UUID                    internshipId;
    private UUID                    evaluatorId;
    private LocalDate               evaluationDate;
    private int                     technicalRating;
    private int                     professionalRating;
    private int                     overallRating;
    private String                  strengths;
    private String                  improvements;
    private String                  comments;
    private InternshipRecommendation recommendation;
    private LocalDateTime           createdAt;
}
