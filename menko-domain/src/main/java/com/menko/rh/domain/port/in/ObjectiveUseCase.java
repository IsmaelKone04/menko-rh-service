package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.Objective;
import com.menko.rh.domain.model.ObjectiveProgress;
import com.menko.rh.domain.model.ObjectiveStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ObjectiveUseCase {

    record CreateObjectiveCommand(
            UUID       employeeId,
            UUID       filialeId,
            UUID       evaluationId,
            String     title,
            String     description,
            LocalDate  dueDate,
            int        targetValue,
            UUID       createdBy
    ) {}

    record UpdateObjectiveCommand(
            String    title,
            String    description,
            LocalDate dueDate,
            int       targetValue
    ) {}

    record AddProgressCommand(
            int    progressValue,
            String comment,
            UUID   reportedBy
    ) {}

    Objective createObjective(CreateObjectiveCommand command);

    Objective updateObjective(UUID id, UUID filialeId, UpdateObjectiveCommand command);

    Objective getById(UUID id, UUID filialeId);

    PagedResult<Objective> listByEmployee(UUID employeeId, UUID filialeId,
                                          ObjectiveStatus status, int page, int size);

    List<Objective> listByEvaluation(UUID evaluationId, UUID filialeId);

    ObjectiveProgress addProgress(UUID objectiveId, UUID filialeId, AddProgressCommand command);

    List<ObjectiveProgress> getProgress(UUID objectiveId, UUID filialeId);

    Objective complete(UUID id, UUID filialeId);

    Objective cancel(UUID id, UUID filialeId);
}
