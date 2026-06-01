package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.WorkAccident;
import com.menko.rh.domain.port.in.WorkAccidentUseCase.AccidentFilter;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkAccidentRepository {
    WorkAccident save(WorkAccident accident);
    Optional<WorkAccident> findById(UUID id);
    List<WorkAccident> findByEmployee(UUID employeeId, UUID filialeId);
    PagedResult<WorkAccident> findByFiliale(UUID filialeId, AccidentFilter filter, int page, int size);
}
