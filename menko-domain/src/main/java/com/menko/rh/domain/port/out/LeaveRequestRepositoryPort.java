package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.LeaveRequest;
import com.menko.rh.domain.model.LeaveRequestStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface LeaveRequestRepositoryPort {

    LeaveRequest save(LeaveRequest leaveRequest);

    Optional<LeaveRequest> findById(UUID id);

    boolean existsOverlap(UUID employeeId, LocalDate startDate, LocalDate endDate, UUID excludeId);

    PagedResult<LeaveRequest> findByEmployee(UUID employeeId, UUID filialeId,
                                             LeaveRequestStatus status,
                                             LocalDate dateFrom, LocalDate dateTo,
                                             int page, int size);

    PagedResult<LeaveRequest> findByFiliale(UUID filialeId,
                                            LeaveRequestStatus status,
                                            LocalDate dateFrom, LocalDate dateTo,
                                            int page, int size);

    PagedResult<LeaveRequest> findPendingForManager(UUID managerId, UUID filialeId,
                                                    int page, int size);
}
