package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.LeaveType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LeaveTypeRepositoryPort {

    LeaveType save(LeaveType leaveType);

    Optional<LeaveType> findById(UUID id);

    Optional<LeaveType> findByCode(String code);

    boolean existsByCode(String code);

    List<LeaveType> findAll(boolean activeOnly);
}
