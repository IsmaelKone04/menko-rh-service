package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.EnrollmentStatus;
import com.menko.rh.domain.model.TrainingEnrollment;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.Optional;
import java.util.UUID;

public interface TrainingEnrollmentRepositoryPort {

    TrainingEnrollment save(TrainingEnrollment enrollment);

    Optional<TrainingEnrollment> findById(UUID id);

    Optional<TrainingEnrollment> findBySessionIdAndEmployeeId(UUID sessionId, UUID employeeId);

    PagedResult<TrainingEnrollment> findByEmployee(UUID employeeId, UUID filialeId, EnrollmentStatus status, int page, int size);

    PagedResult<TrainingEnrollment> findBySession(UUID sessionId, int page, int size);

    boolean existsBySessionIdAndEmployeeId(UUID sessionId, UUID employeeId);

    boolean existsById(UUID id);
}
