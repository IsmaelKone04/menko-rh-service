package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.ObjectiveProgress;

import java.util.List;
import java.util.UUID;

public interface ObjectiveProgressRepositoryPort {

    ObjectiveProgress save(ObjectiveProgress progress);

    List<ObjectiveProgress> findByObjectiveId(UUID objectiveId);
}
