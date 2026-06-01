package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.Objective;
import com.menko.rh.domain.model.ObjectiveStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ObjectiveRepositoryPort {

    Objective save(Objective objective);

    Optional<Objective> findById(UUID id);

    Optional<Objective> findByIdAndFilialeId(UUID id, UUID filialeId);

    PagedResult<Objective> findByEmployee(UUID employeeId, UUID filialeId,
                                          ObjectiveStatus status, int page, int size);

    List<Objective> findByEvaluationId(UUID evaluationId, UUID filialeId);

    boolean existsById(UUID id);
}
