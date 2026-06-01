package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.Interview;
import com.menko.rh.domain.model.InterviewFeedback;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InterviewRepository {

    Interview save(Interview interview);
    Optional<Interview> findById(UUID id);
    Optional<Interview> findByIdAndFilialeId(UUID id, UUID filialeId);
    List<Interview> findByCandidateId(UUID candidateId, UUID filialeId);

    InterviewFeedback saveFeedback(InterviewFeedback feedback);
    Optional<InterviewFeedback> findFeedbackByInterviewAndInterviewer(UUID interviewId, UUID interviewerId);
    List<InterviewFeedback> findFeedbacksByInterviewId(UUID interviewId);
}
