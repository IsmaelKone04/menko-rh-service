package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.AccidentSeverity;
import com.menko.rh.domain.model.WorkAccident;
import com.menko.rh.domain.model.WorkAccidentStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface WorkAccidentUseCase {

    WorkAccident declareAccident(DeclareAccidentCommand command);

    WorkAccident updateAccident(UUID id, UUID filialeId, UpdateAccidentCommand command);

    WorkAccident getById(UUID id, UUID filialeId);

    List<WorkAccident> listByEmployee(UUID employeeId, UUID filialeId);

    PagedResult<WorkAccident> listByFiliale(UUID filialeId, AccidentFilter filter, int page, int size);

    WorkAccident updateStatus(UUID id, UUID filialeId, WorkAccidentStatus status);

    WorkAccident declareToCnps(UUID id, UUID filialeId);

    record DeclareAccidentCommand(
            UUID             employeeId,
            UUID             filialeId,
            LocalDate        accidentDate,
            LocalDate        declarationDate,
            String           description,
            AccidentSeverity severity,
            int              workStoppageDays,
            String           witnessNames,
            String           location,
            UUID             createdBy
    ) {}

    record UpdateAccidentCommand(
            String           description,
            AccidentSeverity severity,
            int              workStoppageDays,
            String           witnessNames,
            String           location
    ) {}

    record AccidentFilter(
            UUID               employeeId,
            AccidentSeverity   severity,
            WorkAccidentStatus status
    ) {}
}
