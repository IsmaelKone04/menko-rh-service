package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "training_plan_items", indexes = {
        @Index(name = "idx_plan_items_plan",    columnList = "plan_id"),
        @Index(name = "idx_plan_items_catalog", columnList = "catalog_id")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TrainingPlanItemJpaEntity {

    @Id
    private UUID id;

    @Column(name = "plan_id", nullable = false)
    private UUID planId;

    @Column(name = "catalog_id", nullable = false)
    private UUID catalogId;

    @Column(name = "planned_sessions", nullable = false)
    private int plannedSessions;

    @Column(name = "allocated_budget", precision = 12, scale = 2)
    private BigDecimal allocatedBudget;
}
