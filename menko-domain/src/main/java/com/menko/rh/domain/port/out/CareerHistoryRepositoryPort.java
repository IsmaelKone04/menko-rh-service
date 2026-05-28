package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.CareerChangeType;
import com.menko.rh.domain.model.CareerHistory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CareerHistoryRepositoryPort {

    CareerHistory save(CareerHistory careerHistory);

    Optional<CareerHistory> findById(UUID id);

    List<CareerHistory> findByEmployeeId(UUID employeeId);

    List<CareerHistory> findByEmployeeIdAndChangeType(UUID employeeId, CareerChangeType changeType);

    Optional<CareerHistory> findLatestByEmployeeId(UUID employeeId);
}
