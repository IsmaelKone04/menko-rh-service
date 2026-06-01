package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.TrainingPlanStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "training_plans", indexes = {
        @Index(name = "idx_training_plans_filiale", columnList = "filiale_id"),
        @Index(name = "idx_training_plans_status",  columnList = "status")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TrainingPlanJpaEntity {

    @Id
    private UUID id;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(nullable = false)
    private int year;

    @Column(precision = 14, scale = 2)
    private BigDecimal budget;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TrainingPlanStatus status;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
