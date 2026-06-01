package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.Evaluation;
import com.menko.rh.domain.model.EvaluationScore;
import com.menko.rh.domain.model.EvaluationStatus;
import com.menko.rh.domain.model.EvaluationType;
import com.menko.rh.domain.valueobject.PagedResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface EvaluationUseCase {

    record CreateEvaluationCommand(
            UUID           templateId,
            UUID           employeeId,
            UUID           filialeId,
            UUID           evaluatorId,
            EvaluationType type,
            LocalDate      periodStart,
            LocalDate      periodEnd,
            UUID           createdBy
    ) {}

    record SubmitEvaluationCommand(
            List<ScoreEntry> scores,
            String           generalComment,
            UUID             evaluatorId
    ) {
        public record ScoreEntry(UUID criteriaId, BigDecimal score, String comment) {}
    }

    record EvaluationFilter(
            UUID              employeeId,
            EvaluationType    type,
            EvaluationStatus  status,
            LocalDate         periodStart,
            LocalDate         periodEnd
    ) {}

    Evaluation createEvaluation(CreateEvaluationCommand command);

    Evaluation submitScores(UUID id, UUID filialeId, SubmitEvaluationCommand command);

    Evaluation validateByManager(UUID id, UUID filialeId, UUID managerId, String comment);

    Evaluation validateByRH(UUID id, UUID filialeId, UUID rhId, String comment);

    Evaluation complete(UUID id, UUID filialeId);

    Evaluation getById(UUID id, UUID filialeId);

    PagedResult<Evaluation> listByEmployee(UUID employeeId, UUID filialeId,
                                           EvaluationFilter filter, int page, int size);

    PagedResult<Evaluation> listByFiliale(UUID filialeId,
                                          EvaluationFilter filter, int page, int size);

    PagedResult<Evaluation> listPendingForEvaluator(UUID evaluatorId, UUID filialeId,
                                                    int page, int size);

    List<EvaluationScore> getScores(UUID evaluationId, UUID filialeId);
}
