package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.Interview;
import com.menko.rh.domain.model.InterviewFeedback;
import com.menko.rh.domain.model.InterviewRecommendation;
import com.menko.rh.domain.model.InterviewType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface InterviewUseCase {

    record ScheduleInterviewCommand(
            UUID candidateId,
            UUID filialeId,
            UUID interviewerId,
            LocalDateTime scheduledAt,
            InterviewType type,
            String location,
            String notes) {}

    record SubmitFeedbackCommand(
            UUID interviewId,
            UUID interviewerId,
            int rating,
            String strengths,
            String weaknesses,
            InterviewRecommendation recommendation,
            String notes) {}

    Interview scheduleInterview(ScheduleInterviewCommand command);
    Interview complete(UUID id, UUID filialeId);
    Interview cancel(UUID id, UUID filialeId);
    Interview markNoShow(UUID id, UUID filialeId);
    Interview getById(UUID id, UUID filialeId);
    List<Interview> listByCandidate(UUID candidateId, UUID filialeId);
    InterviewFeedback submitFeedback(SubmitFeedbackCommand command);
    List<InterviewFeedback> getFeedbacks(UUID interviewId, UUID filialeId);
}
