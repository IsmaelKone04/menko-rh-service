package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.DisciplinarySanctionCode;
import com.menko.rh.domain.model.DisciplinaryType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DisciplinaryTypeRepositoryPort {

    DisciplinaryType save(DisciplinaryType type);

    Optional<DisciplinaryType> findById(UUID id);

    List<DisciplinaryType> findAll();

    List<DisciplinaryType> findBySanctionCode(DisciplinarySanctionCode code);

    boolean existsById(UUID id);
}
