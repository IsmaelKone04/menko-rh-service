package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "evaluation_scores", indexes = {
        @Index(name = "idx_eval_scores_evaluation", columnList = "evaluation_id")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EvaluationScoreJpaEntity {

    @Id
    private UUID id;

    @Column(name = "evaluation_id", nullable = false)
    private UUID evaluationId;

    @Column(name = "criteria_id", nullable = false)
    private UUID criteriaId;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal score;

    @Column(columnDefinition = "TEXT")
    private String comment;
}
