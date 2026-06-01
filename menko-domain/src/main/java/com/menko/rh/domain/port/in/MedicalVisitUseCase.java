package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.MedicalVisit;
import com.menko.rh.domain.model.MedicalVisitResult;
import com.menko.rh.domain.model.MedicalVisitType;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface MedicalVisitUseCase {

    MedicalVisit createVisit(CreateVisitCommand command);

    MedicalVisit updateVisit(UUID id, UUID filialeId, UpdateVisitCommand command);

    MedicalVisit getById(UUID id, UUID filialeId);

    List<MedicalVisit> listByEmployee(UUID employeeId, UUID filialeId);

    PagedResult<MedicalVisit> listByFiliale(UUID filialeId, VisitFilter filter, int page, int size);

    List<MedicalVisit> listExpiring(UUID filialeId, int daysAhead);

    record CreateVisitCommand(
            UUID               employeeId,
            UUID               filialeId,
            LocalDate          visitDate,
            MedicalVisitType   visitType,
            MedicalVisitResult result,
            String             doctorName,
            LocalDate          nextVisitDate,
            String             restrictions,
            String             notes,
            UUID               createdBy
    ) {}

    record UpdateVisitCommand(
            MedicalVisitResult result,
            String             doctorName,
            LocalDate          nextVisitDate,
            String             restrictions,
            String             notes
    ) {}

    record VisitFilter(
            UUID               employeeId,
            MedicalVisitType   visitType,
            MedicalVisitResult result
    ) {}
}
