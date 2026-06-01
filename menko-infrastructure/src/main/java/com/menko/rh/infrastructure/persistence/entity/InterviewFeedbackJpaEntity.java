package com.menko.rh.infrastructure.persistence.entity;

import com.menko.rh.domain.model.InterviewRecommendation;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "interview_feedbacks", indexes = {
        @Index(name = "idx_interview_feedbacks_interview", columnList = "interview_id")
},
uniqueConstraints = {
        @UniqueConstraint(name = "uq_feedback_interview_interviewer",
                columnNames = {"interview_id", "interviewer_id"})
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class InterviewFeedbackJpaEntity {

    @Id
    private UUID id;

    @Column(name = "interview_id", nullable = false)
    private UUID interviewId;

    @Column(name = "interviewer_id", nullable = false)
    private UUID interviewerId;

    @Column(nullable = false)
    private int rating;

    @Column(columnDefinition = "TEXT")
    private String strengths;

    @Column(columnDefinition = "TEXT")
    private String weaknesses;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InterviewRecommendation recommendation;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
