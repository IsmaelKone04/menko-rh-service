package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.DisciplinaryRecord;
import com.menko.rh.domain.model.DisciplinaryRecordStatus;
import com.menko.rh.domain.model.DisciplinarySanctionCode;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface DisciplinaryRecordRepositoryPort {

    DisciplinaryRecord save(DisciplinaryRecord record);

    Optional<DisciplinaryRecord> findById(UUID id);

    Optional<DisciplinaryRecord> findByIdAndFilialeId(UUID id, UUID filialeId);

    PagedResult<DisciplinaryRecord> findByFiliale(UUID filialeId,
                                                   UUID employeeId,
                                                   DisciplinarySanctionCode sanctionCode,
                                                   DisciplinaryRecordStatus status,
                                                   LocalDate from,
                                                   LocalDate to,
                                                   int page, int size);

    PagedResult<DisciplinaryRecord> findByEmployee(UUID employeeId,
                                                    UUID filialeId,
                                                    DisciplinarySanctionCode sanctionCode,
                                                    DisciplinaryRecordStatus status,
                                                    LocalDate from,
                                                    LocalDate to,
                                                    int page, int size);

    boolean existsById(UUID id);
}
