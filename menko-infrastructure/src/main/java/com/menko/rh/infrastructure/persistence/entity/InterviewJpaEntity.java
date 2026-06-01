package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.InterviewStatus;
import com.menko.rh.domain.model.InterviewType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "interviews", indexes = {
        @Index(name = "idx_interviews_candidate",   columnList = "candidate_id"),
        @Index(name = "idx_interviews_interviewer", columnList = "interviewer_id"),
        @Index(name = "idx_interviews_scheduled",   columnList = "scheduled_at")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class InterviewJpaEntity {

    @Id
    private UUID id;

    @Column(name = "candidate_id", nullable = false)
    private UUID candidateId;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(name = "interviewer_id", nullable = false)
    private UUID interviewerId;

    @Column(name = "scheduled_at", nullable = false)
    private LocalDateTime scheduledAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InterviewType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InterviewStatus status;

    @Column(length = 200)
    private String location;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
