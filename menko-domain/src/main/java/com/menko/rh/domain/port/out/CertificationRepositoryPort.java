package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.Certification;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CertificationRepositoryPort {

    Certification save(Certification certification);

    Optional<Certification> findById(UUID id);

    Optional<Certification> findByIdAndEmployeeFilialeId(UUID id, UUID filialeId);

    PagedResult<Certification> findByEmployee(UUID employeeId, UUID filialeId, int page, int size);

    List<Certification> findExpiringBefore(UUID filialeId, LocalDate before);

    boolean existsById(UUID id);
}
