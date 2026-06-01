package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.LeaveBalance;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LeaveBalanceRepositoryPort {

    LeaveBalance save(LeaveBalance leaveBalance);

    Optional<LeaveBalance> findByEmployeeAndTypeAndYear(UUID employeeId, UUID leaveTypeId, int year);

    List<LeaveBalance> findByEmployeeAndYear(UUID employeeId, int year);

    List<LeaveBalance> findByFilialeAndYear(UUID filialeId, int year);
}
