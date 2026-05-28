package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.EmergencyContactNotFoundException;
import com.menko.rh.domain.exception.EmployeeNotFoundException;
import com.menko.rh.domain.model.EmergencyContact;
import com.menko.rh.domain.port.in.EmergencyContactUseCase;
import com.menko.rh.domain.port.out.EmergencyContactRepositoryPort;
import com.menko.rh.domain.port.out.EmployeeRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmergencyContactUseCaseImpl implements EmergencyContactUseCase {

    private final EmergencyContactRepositoryPort emergencyContactRepository;
    private final EmployeeRepositoryPort employeeRepository;

    @Override
    @Transactional
    public EmergencyContact create(CreateEmergencyContactCommand command) {
        // Verify employee belongs to the filiale
        employeeRepository.findByIdAndFilialeId(command.employeeId(), command.filialeId())
                .orElseThrow(() -> new EmployeeNotFoundException(command.employeeId().toString()));

        if (command.primary()) {
            emergencyContactRepository.clearPrimaryForEmployee(command.employeeId());
        }

        EmergencyContact contact = EmergencyContact.builder()
                .id(UUID.randomUUID())
                .employeeId(command.employeeId())
                .name(command.name())
                .relationship(command.relationship())
                .phonePrimary(command.phonePrimary())
                .phoneSecondary(command.phoneSecondary())
                .email(command.email())
                .primary(command.primary())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return emergencyContactRepository.save(contact);
    }

    @Override
    @Transactional
    public EmergencyContact update(UpdateEmergencyContactCommand command) {
        // Verify employee belongs to the filiale
        employeeRepository.findByIdAndFilialeId(command.employeeId(), command.filialeId())
                .orElseThrow(() -> new EmployeeNotFoundException(command.employeeId().toString()));

        EmergencyContact existing = emergencyContactRepository
                .findByIdAndEmployeeId(command.id(), command.employeeId())
                .orElseThrow(() -> new EmergencyContactNotFoundException(command.id().toString()));

        EmergencyContact updated = existing.toBuilder()
                .name(command.name())
                .relationship(command.relationship())
                .phonePrimary(command.phonePrimary())
                .phoneSecondary(command.phoneSecondary())
                .email(command.email())
                .updatedAt(LocalDateTime.now())
                .build();

        return emergencyContactRepository.save(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmergencyContact> listByEmployee(UUID employeeId, UUID filialeId) {
        employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));

        return emergencyContactRepository.findByEmployeeId(employeeId);
    }

    @Override
    @Transactional
    public void setPrimary(UUID id, UUID employeeId, UUID filialeId) {
        employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));

        EmergencyContact contact = emergencyContactRepository.findByIdAndEmployeeId(id, employeeId)
                .orElseThrow(() -> new EmergencyContactNotFoundException(id.toString()));

        emergencyContactRepository.clearPrimaryForEmployee(employeeId);

        EmergencyContact updated = contact.toBuilder()
                .primary(true)
                .updatedAt(LocalDateTime.now())
                .build();

        emergencyContactRepository.save(updated);
    }

    @Override
    @Transactional
    public void delete(UUID id, UUID employeeId, UUID filialeId) {
        employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));

        emergencyContactRepository.findByIdAndEmployeeId(id, employeeId)
                .orElseThrow(() -> new EmergencyContactNotFoundException(id.toString()));

        emergencyContactRepository.delete(id);
    }
}
