package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.OvertimeRequest;
import com.menko.rh.domain.model.OvertimeStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.Optional;
import java.util.UUID;

public interface OvertimeRequestRepositoryPort {

    OvertimeRequest save(OvertimeRequest overtimeRequest);

    Optional<OvertimeRequest> findById(UUID id);

    PagedResult<OvertimeRequest> findByEmployee(UUID employeeId, UUID filialeId,
                                                OvertimeStatus status, int page, int size);

    PagedResult<OvertimeRequest> findByFiliale(UUID filialeId,
                                               OvertimeStatus status, int page, int size);

    PagedResult<OvertimeRequest> findPendingForManager(UUID managerId, UUID filialeId,
                                                       int page, int size);
}
