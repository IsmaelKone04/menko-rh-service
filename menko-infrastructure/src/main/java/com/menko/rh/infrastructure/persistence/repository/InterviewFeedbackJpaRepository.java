package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.InterviewFeedbackJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InterviewFeedbackJpaRepository extends JpaRepository<InterviewFeedbackJpaEntity, UUID> {

    Optional<InterviewFeedbackJpaEntity> findByInterviewIdAndInterviewerId(UUID interviewId, UUID interviewerId);
    List<InterviewFeedbackJpaEntity> findByInterviewIdOrderByCreatedAtDesc(UUID interviewId);
}
