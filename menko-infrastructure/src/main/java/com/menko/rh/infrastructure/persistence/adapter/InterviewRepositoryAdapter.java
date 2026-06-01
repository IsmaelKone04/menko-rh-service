package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.out.InterviewRepository;
import com.menko.rh.infrastructure.persistence.entity.InterviewFeedbackJpaEntity;
import com.menko.rh.infrastructure.persistence.entity.InterviewJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.InterviewFeedbackJpaRepository;
import com.menko.rh.infrastructure.persistence.repository.InterviewJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class InterviewRepositoryAdapter implements InterviewRepository {

    private final InterviewJpaRepository         interviewJpaRepository;
    private final InterviewFeedbackJpaRepository feedbackJpaRepository;

    @Override
    public Interview save(Interview interview) {
        return toDomain(interviewJpaRepository.save(toEntity(interview)));
    }

    @Override
    public Optional<Interview> findById(UUID id) {
        return interviewJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Interview> findByIdAndFilialeId(UUID id, UUID filialeId) {
        return interviewJpaRepository.findByIdAndFilialeId(id, filialeId).map(this::toDomain);
    }

    @Override
    public List<Interview> findByCandidateId(UUID candidateId, UUID filialeId) {
        return interviewJpaRepository
                .findByCandidateIdAndFilialeIdOrderByScheduledAtDesc(candidateId, filialeId)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public InterviewFeedback saveFeedback(InterviewFeedback feedback) {
        return feedbackToDomain(feedbackJpaRepository.save(feedbackToEntity(feedback)));
    }

    @Override
    public Optional<InterviewFeedback> findFeedbackByInterviewAndInterviewer(UUID interviewId, UUID interviewerId) {
        return feedbackJpaRepository
                .findByInterviewIdAndInterviewerId(interviewId, interviewerId)
                .map(this::feedbackToDomain);
    }

    @Override
    public List<InterviewFeedback> findFeedbacksByInterviewId(UUID interviewId) {
        return feedbackJpaRepository
                .findByInterviewIdOrderByCreatedAtDesc(interviewId)
                .stream().map(this::feedbackToDomain).toList();
    }

    private Interview toDomain(InterviewJpaEntity e) {
        return Interview.builder()
                .id(e.getId())
                .candidateId(e.getCandidateId())
                .filialeId(e.getFilialeId())
                .interviewerId(e.getInterviewerId())
                .scheduledAt(e.getScheduledAt())
                .type(e.getType())
                .status(e.getStatus())
                .location(e.getLocation())
                .notes(e.getNotes())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private InterviewJpaEntity toEntity(Interview i) {
        return InterviewJpaEntity.builder()
                .id(i.getId())
                .candidateId(i.getCandidateId())
                .filialeId(i.getFilialeId())
                .interviewerId(i.getInterviewerId())
                .scheduledAt(i.getScheduledAt())
                .type(i.getType())
                .status(i.getStatus())
                .location(i.getLocation())
                .notes(i.getNotes())
                .build();
    }

    private InterviewFeedback feedbackToDomain(InterviewFeedbackJpaEntity e) {
        return InterviewFeedback.builder()
                .id(e.getId())
                .interviewId(e.getInterviewId())
                .interviewerId(e.getInterviewerId())
                .rating(e.getRating())
                .strengths(e.getStrengths())
                .weaknesses(e.getWeaknesses())
                .recommendation(e.getRecommendation())
                .notes(e.getNotes())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private InterviewFeedbackJpaEntity feedbackToEntity(InterviewFeedback f) {
        return InterviewFeedbackJpaEntity.builder()
                .id(f.getId())
                .interviewId(f.getInterviewId())
                .interviewerId(f.getInterviewerId())
                .rating(f.getRating())
                .strengths(f.getStrengths())
                .weaknesses(f.getWeaknesses())
                .recommendation(f.getRecommendation())
                .notes(f.getNotes())
                .build();
    }
}
