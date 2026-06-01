package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "evaluation_criteria", indexes = {
        @Index(name = "idx_eval_criteria_template", columnList = "template_id")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EvaluationCriteriaJpaEntity {

    @Id
    private UUID id;

    @Column(name = "template_id", nullable = false)
    private UUID templateId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "max_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal maxScore;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal weight;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;
}
