package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.TrainingSessionStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "training_sessions", indexes = {
        @Index(name = "idx_training_sessions_cat",    columnList = "catalog_id"),
        @Index(name = "idx_training_sessions_status", columnList = "status"),
        @Index(name = "idx_training_sessions_dates",  columnList = "start_date,end_date")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class TrainingSessionJpaEntity {

    @Id
    private UUID id;

    @Column(name = "catalog_id", nullable = false)
    private UUID catalogId;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(length = 200)
    private String location;

    @Column(name = "max_participants", nullable = false)
    private int maxParticipants;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TrainingSessionStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
