package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.EnrollmentStatus;
import com.menko.rh.domain.model.TrainingEnrollment;
import com.menko.rh.domain.valueobject.PagedResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface TrainingEnrollmentUseCase {

    record EnrollCommand(
            UUID sessionId,
            UUID employeeId,
            UUID enrolledBy
    ) {}

    record CompleteEnrollmentCommand(
            LocalDate completionDate,
            BigDecimal score
    ) {}

    TrainingEnrollment enroll(UUID filialeId, EnrollCommand command);

    TrainingEnrollment completeEnrollment(UUID id, UUID filialeId, CompleteEnrollmentCommand command);

    TrainingEnrollment cancelEnrollment(UUID id, UUID filialeId, UUID cancelledBy);

    TrainingEnrollment getById(UUID id, UUID filialeId);

    PagedResult<TrainingEnrollment> listByEmployee(UUID employeeId, UUID filialeId, EnrollmentStatus status, int page, int size);

    PagedResult<TrainingEnrollment> listBySession(UUID sessionId, UUID filialeId, int page, int size);
}
