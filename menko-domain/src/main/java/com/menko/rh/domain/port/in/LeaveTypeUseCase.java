package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.LeaveType;

import java.util.List;
import java.util.UUID;

public interface LeaveTypeUseCase {

    record CreateLeaveTypeCommand(
            String  code,
            String  label,
            boolean paid,
            boolean requiresMedicalCertificate,
            Integer maxDaysPerYear,
            int     defaultDays
    ) {}

    record UpdateLeaveTypeCommand(
            UUID    id,
            String  label,
            boolean paid,
            boolean requiresMedicalCertificate,
            Integer maxDaysPerYear,
            int     defaultDays,
            boolean active
    ) {}

    LeaveType create(CreateLeaveTypeCommand command);

    LeaveType update(UpdateLeaveTypeCommand command);

    LeaveType getById(UUID id);

    LeaveType getByCode(String code);

    List<LeaveType> listAll(boolean activeOnly);
}
