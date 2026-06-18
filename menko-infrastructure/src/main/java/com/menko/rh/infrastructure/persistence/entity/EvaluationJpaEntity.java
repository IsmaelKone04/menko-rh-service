package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.EvaluationStatus;
import com.menko.rh.domain.model.EvaluationType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "evaluations", indexes = {
        @Index(name = "idx_evaluations_employee", columnList = "employee_id"),
        @Index(name = "idx_evaluations_filiale",  columnList = "filiale_id"),
        @Index(name = "idx_evaluations_status",   columnList = "status")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EvaluationJpaEntity {

    @Id
    private UUID id;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "template_id", nullable = false)
    private UUID templateId;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(name = "evaluator_id")
    private UUID evaluatorId;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EvaluationType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EvaluationStatus status;

    @Column(name = "overall_score", precision = 5, scale = 2)
    private BigDecimal overallScore;

    @Column(name = "manager_comment", columnDefinition = "TEXT")
    private String managerComment;

    @Column(name = "rh_comment", columnDefinition = "TEXT")
    private String rhComment;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(columnDefinition = "TEXT")
    private String recommendations;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "manager_validated_at")
    private LocalDateTime managerValidatedAt;

    @Column(name = "rh_validated_at")
    private LocalDateTime rhValidatedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
