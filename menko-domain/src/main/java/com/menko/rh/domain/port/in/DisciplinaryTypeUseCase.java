package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.DisciplinarySanctionCode;
import com.menko.rh.domain.model.DisciplinaryType;

import java.util.List;
import java.util.UUID;

public interface DisciplinaryTypeUseCase {

    record CreateTypeCommand(
            String name,
            DisciplinarySanctionCode code,
            String description,
            int legalDelayDays
    ) {}

    record UpdateTypeCommand(
            String name,
            String description,
            int legalDelayDays
    ) {}

    DisciplinaryType createType(CreateTypeCommand command);

    DisciplinaryType updateType(UUID id, UpdateTypeCommand command);

    DisciplinaryType getById(UUID id);

    List<DisciplinaryType> listAll();

    List<DisciplinaryType> listBySanctionCode(DisciplinarySanctionCode code);

    void deactivateType(UUID id);
}
