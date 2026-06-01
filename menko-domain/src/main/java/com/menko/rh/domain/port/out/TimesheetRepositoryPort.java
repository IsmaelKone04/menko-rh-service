package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.Timesheet;
import com.menko.rh.domain.model.TimesheetStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface TimesheetRepositoryPort {

    Timesheet save(Timesheet timesheet);

    Optional<Timesheet> findById(UUID id);

    Optional<Timesheet> findByEmployeeAndDate(UUID employeeId, LocalDate date);

    PagedResult<Timesheet> findByEmployee(UUID employeeId, UUID filialeId,
                                          TimesheetStatus status,
                                          LocalDate dateFrom, LocalDate dateTo,
                                          int page, int size);

    PagedResult<Timesheet> findByFiliale(UUID filialeId,
                                         TimesheetStatus status,
                                         LocalDate dateFrom, LocalDate dateTo,
                                         int page, int size);
}
