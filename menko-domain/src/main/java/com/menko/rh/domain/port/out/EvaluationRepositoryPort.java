package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.Evaluation;
import com.menko.rh.domain.model.EvaluationStatus;
import com.menko.rh.domain.model.EvaluationType;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface EvaluationRepositoryPort {

    Evaluation save(Evaluation evaluation);

    Optional<Evaluation> findById(UUID id);

    Optional<Evaluation> findByIdAndFilialeId(UUID id, UUID filialeId);

    PagedResult<Evaluation> findByEmployee(UUID employeeId, UUID filialeId,
                                           EvaluationType type, EvaluationStatus status,
                                           LocalDate periodStart, LocalDate periodEnd,
                                           int page, int size);

    PagedResult<Evaluation> findByFiliale(UUID filialeId,
                                          EvaluationType type, EvaluationStatus status,
                                          LocalDate periodStart, LocalDate periodEnd,
                                          int page, int size);

    PagedResult<Evaluation> findPendingForEvaluator(UUID evaluatorId, UUID filialeId,
                                                    int page, int size);

    boolean existsById(UUID id);
}
