package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.InternshipRecommendation;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "internship_evaluations", indexes = {
        @Index(name = "idx_internship_evals", columnList = "internship_id")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class InternshipEvaluationJpaEntity {

    @Id
    private UUID id;

    @Column(name = "internship_id", nullable = false)
    private UUID internshipId;

    @Column(name = "evaluator_id", nullable = false)
    private UUID evaluatorId;

    @Column(name = "evaluation_date", nullable = false)
    private LocalDate evaluationDate;

    @Column(name = "technical_rating", nullable = false)
    private int technicalRating;

    @Column(name = "professional_rating", nullable = false)
    private int professionalRating;

    @Column(name = "overall_rating", nullable = false)
    private int overallRating;

    @Column(columnDefinition = "TEXT")
    private String strengths;

    @Column(columnDefinition = "TEXT")
    private String improvements;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private InternshipRecommendation recommendation;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
