package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.Certification;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface CertificationUseCase {

    record AddCertificationCommand(
            UUID employeeId,
            String name,
            String issuer,
            LocalDate obtainedDate,
            LocalDate expiryDate,
            UUID sessionId,
            UUID createdBy
    ) {}

    record UpdateCertificationCommand(
            String name,
            String issuer,
            LocalDate obtainedDate,
            LocalDate expiryDate
    ) {}

    Certification addCertification(UUID filialeId, AddCertificationCommand command);

    Certification updateCertification(UUID id, UUID filialeId, UpdateCertificationCommand command);

    Certification getById(UUID id, UUID filialeId);

    PagedResult<Certification> listByEmployee(UUID employeeId, UUID filialeId, int page, int size);

    List<Certification> listExpiringBefore(UUID filialeId, LocalDate before);
}
