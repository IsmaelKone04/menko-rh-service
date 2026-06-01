package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.DuplicateInterviewFeedbackException;
import com.menko.rh.domain.exception.InterviewNotFoundException;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.InterviewUseCase;
import com.menko.rh.domain.port.out.InterviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InterviewUseCaseImpl implements InterviewUseCase {

    private final InterviewRepository repository;

    @Override
    public Interview scheduleInterview(ScheduleInterviewCommand cmd) {
        Interview interview = Interview.builder()
                .id(UUID.randomUUID())
                .candidateId(cmd.candidateId())
                .filialeId(cmd.filialeId())
                .interviewerId(cmd.interviewerId())
                .scheduledAt(cmd.scheduledAt())
                .type(cmd.type())
                .status(InterviewStatus.SCHEDULED)
                .location(cmd.location())
                .notes(cmd.notes())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        return repository.save(interview);
    }

    @Override
    public Interview complete(UUID id, UUID filialeId) {
        Interview existing = findOrThrow(id, filialeId);
        return repository.save(existing.toBuilder()
                .status(InterviewStatus.COMPLETED)
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public Interview cancel(UUID id, UUID filialeId) {
        Interview existing = findOrThrow(id, filialeId);
        return repository.save(existing.toBuilder()
                .status(InterviewStatus.CANCELLED)
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public Interview markNoShow(UUID id, UUID filialeId) {
        Interview existing = findOrThrow(id, filialeId);
        return repository.save(existing.toBuilder()
                .status(InterviewStatus.NO_SHOW)
                .updatedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public Interview getById(UUID id, UUID filialeId) {
        return findOrThrow(id, filialeId);
    }

    @Override
    public List<Interview> listByCandidate(UUID candidateId, UUID filialeId) {
        return repository.findByCandidateId(candidateId, filialeId);
    }

    @Override
    public InterviewFeedback submitFeedback(SubmitFeedbackCommand cmd) {
        repository.findByIdAndFilialeId(cmd.interviewId(), null);
        boolean alreadyExists = repository.findFeedbackByInterviewAndInterviewer(
                cmd.interviewId(), cmd.interviewerId()).isPresent();
        if (alreadyExists) {
            throw new DuplicateInterviewFeedbackException(cmd.interviewId().toString());
        }
        InterviewFeedback feedback = InterviewFeedback.builder()
                .id(UUID.randomUUID())
                .interviewId(cmd.interviewId())
                .interviewerId(cmd.interviewerId())
                .rating(cmd.rating())
                .strengths(cmd.strengths())
                .weaknesses(cmd.weaknesses())
                .recommendation(cmd.recommendation())
                .notes(cmd.notes())
                .createdAt(LocalDateTime.now())
                .build();
        return repository.saveFeedback(feedback);
    }

    @Override
    public List<InterviewFeedback> getFeedbacks(UUID interviewId, UUID filialeId) {
        findOrThrow(interviewId, filialeId);
        return repository.findFeedbacksByInterviewId(interviewId);
    }

    private Interview findOrThrow(UUID id, UUID filialeId) {
        if (filialeId != null) {
            return repository.findByIdAndFilialeId(id, filialeId)
                    .orElseThrow(() -> new InterviewNotFoundException(id.toString()));
        }
        return repository.findById(id)
                .orElseThrow(() -> new InterviewNotFoundException(id.toString()));
    }
}
