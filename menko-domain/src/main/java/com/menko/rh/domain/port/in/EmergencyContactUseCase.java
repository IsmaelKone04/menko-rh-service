package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.EmergencyContact;

import java.util.List;
import java.util.UUID;

public interface EmergencyContactUseCase {

    record CreateEmergencyContactCommand(
            UUID employeeId,
            UUID filialeId,
            String name,
            String relationship,
            String phonePrimary,
            String phoneSecondary,
            String email,
            boolean primary
    ) {}

    record UpdateEmergencyContactCommand(
            UUID id,
            UUID employeeId,
            UUID filialeId,
            String name,
            String relationship,
            String phonePrimary,
            String phoneSecondary,
            String email
    ) {}

    EmergencyContact create(CreateEmergencyContactCommand command);

    EmergencyContact update(UpdateEmergencyContactCommand command);

    List<EmergencyContact> listByEmployee(UUID employeeId, UUID filialeId);

    void setPrimary(UUID id, UUID employeeId, UUID filialeId);

    void delete(UUID id, UUID employeeId, UUID filialeId);
}
