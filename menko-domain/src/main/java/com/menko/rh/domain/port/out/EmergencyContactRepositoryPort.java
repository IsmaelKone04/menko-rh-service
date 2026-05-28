package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.EmergencyContact;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmergencyContactRepositoryPort {

    EmergencyContact save(EmergencyContact contact);

    Optional<EmergencyContact> findById(UUID id);

    Optional<EmergencyContact> findByIdAndEmployeeId(UUID id, UUID employeeId);

    List<EmergencyContact> findByEmployeeId(UUID employeeId);

    Optional<EmergencyContact> findPrimaryByEmployeeId(UUID employeeId);

    void clearPrimaryForEmployee(UUID employeeId);

    void delete(UUID id);
}
