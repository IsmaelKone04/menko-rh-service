package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.CandidateSource;
import com.menko.rh.domain.model.CandidateStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "candidates", indexes = {
        @Index(name = "idx_candidates_filiale",     columnList = "filiale_id"),
        @Index(name = "idx_candidates_job_posting", columnList = "job_posting_id"),
        @Index(name = "idx_candidates_status",      columnList = "status"),
        @Index(name = "idx_candidates_email",       columnList = "email")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class CandidateJpaEntity {

    @Id
    private UUID id;

    @Column(name = "job_posting_id")
    private UUID jobPostingId;

    @Column(name = "filiale_id", nullable = false)
    private UUID filialeId;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(length = 30)
    private String phone;

    @Column(name = "cv_path", length = 500)
    private String cvPath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CandidateSource source;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CandidateStatus status;

    private Integer score;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "in_talent_pool", nullable = false)
    private boolean inTalentPool;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
