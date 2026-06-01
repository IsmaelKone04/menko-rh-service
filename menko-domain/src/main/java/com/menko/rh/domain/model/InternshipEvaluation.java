package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class InternshipEvaluation {

    private final UUID                    id;
    private final UUID                    internshipId;
    private final UUID                    evaluatorId;
    private final LocalDate               evaluationDate;
    private final int                     technicalRating;
    private final int                     professionalRating;
    private final int                     overallRating;
    private final String                  strengths;
    private final String                  improvements;
    private final String                  comments;
    private final InternshipRecommendation recommendation;
    private final LocalDateTime           createdAt;
}
