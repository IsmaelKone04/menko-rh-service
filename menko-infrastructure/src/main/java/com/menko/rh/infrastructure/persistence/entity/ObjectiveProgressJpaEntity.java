package com.menko.rh.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "objective_progress", indexes = {
        @Index(name = "idx_obj_progress_objective", columnList = "objective_id")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ObjectiveProgressJpaEntity {

    @Id
    private UUID id;

    @Column(name = "objective_id", nullable = false)
    private UUID objectiveId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String note;

    @Column(name = "progress_pct", nullable = false)
    private int progressPct;

    @Column(name = "noted_by")
    private UUID notedBy;

    @Column(name = "noted_at", nullable = false)
    private LocalDateTime notedAt;
}
