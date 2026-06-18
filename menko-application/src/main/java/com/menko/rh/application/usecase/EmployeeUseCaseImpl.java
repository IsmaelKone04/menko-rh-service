package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.EmployeeNotFoundException;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.EmployeeUseCase;
import com.menko.rh.domain.port.out.CareerHistoryRepositoryPort;
import com.menko.rh.domain.port.out.EmployeeRepositoryPort;
import com.menko.rh.domain.port.out.MatriculeSequenceRepositoryPort;
import com.menko.rh.domain.valueobject.MatriculeSequence;
import com.menko.rh.domain.valueobject.PagedResult;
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
public class EmployeeUseCaseImpl implements EmployeeUseCase {

    private static final String DEFAULT_SORT = "lastName,asc";

    private final EmployeeRepositoryPort employeeRepository;
    private final CareerHistoryRepositoryPort careerHistoryRepository;
    private final MatriculeSequenceRepositoryPort matriculeSequenceRepository;

    @Override
    @Transactional
    public Employee createEmployee(CreateEmployeeCommand command) {
        MatriculeSequence sequence = matriculeSequenceRepository.getAndIncrement(command.filialeId());
        String employeeNumber = sequence.generate().value();

        EmploymentStatus initialStatus = command.probationEndDate() != null
                ? EmploymentStatus.PROBATION
                : EmploymentStatus.ACTIVE;

        Employee employee = Employee.builder()
                .id(UUID.randomUUID())
                .userId(command.userId())
                .filialeId(command.filialeId())
                .departmentId(command.departmentId())
                .positionId(command.positionId())
                .managerId(command.managerId())
                .employeeNumber(employeeNumber)
                .firstName(command.firstName())
                .lastName(command.lastName())
                .dateOfBirth(command.dateOfBirth())
                .gender(command.gender())
                .nationality(command.nationality())
                .qualificationLevel(command.qualificationLevel())
                .nationalId(command.nationalId())
                .cnpsNumber(command.cnpsNumber())
                .professionalEmail(command.professionalEmail())
                .personalEmail(command.personalEmail())
                .phonePrimary(command.phonePrimary())
                .phoneSecondary(command.phoneSecondary())
                .address(command.address())
                .city(command.city())
                .country(command.country())
                .hireDate(command.hireDate())
                .contractType(command.contractType())
                .contractStartDate(command.contractStartDate())
                .contractEndDate(command.contractEndDate())
                .probationEndDate(command.probationEndDate())
                .employmentStatus(initialStatus)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(command.userId())
                .updatedBy(command.userId())
                .build();

        Employee saved = employeeRepository.save(employee);

        CareerHistory hireHistory = CareerHistory.builder()
                .id(UUID.randomUUID())
                .employeeId(saved.getId())
                .changeType(CareerChangeType.HIRE)
                .effectiveDate(command.hireDate())
                .filialeFromId(command.filialeId())
                .departmentFromId(command.departmentId())
                .positionFromId(command.positionId())
                .contractTypeFrom(command.contractType())
                .employmentStatusFrom(initialStatus)
                .filialeToId(command.filialeId())
                .departmentToId(command.departmentId())
                .positionToId(command.positionId())
                .contractTypeTo(command.contractType())
                .employmentStatusTo(initialStatus)
                .approvedBy(command.userId())
                .createdAt(LocalDateTime.now())
                .createdBy(command.userId())
                .build();

        careerHistoryRepository.save(hireHistory);

        log.info("Employee created: number={}, filiale={}", employeeNumber, command.filialeId());
        return saved;
    }

    @Override
    @Transactional
    public Employee updateEmployee(UpdateEmployeeCommand command) {
        Employee existing = employeeRepository.findByIdAndFilialeId(command.id(), command.filialeId())
                .orElseThrow(() -> new EmployeeNotFoundException(command.id().toString()));

        Employee updated = existing.toBuilder()
                .firstName(command.firstName())
                .lastName(command.lastName())
                .dateOfBirth(command.dateOfBirth())
                .gender(command.gender())
                .nationality(command.nationality())
                .qualificationLevel(command.qualificationLevel())
                .nationalId(command.nationalId())
                .cnpsNumber(command.cnpsNumber())
                .personalEmail(command.personalEmail())
                .phonePrimary(command.phonePrimary())
                .phoneSecondary(command.phoneSecondary())
                .address(command.address())
                .city(command.city())
                .country(command.country())
                .updatedAt(LocalDateTime.now())
                .updatedBy(command.updatedBy())
                .build();

        return employeeRepository.save(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public Employee getById(UUID id, UUID filialeId) {
        return employeeRepository.findByIdAndFilialeId(id, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(id.toString()));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<Employee> listByFiliale(EmployeeFilter filter, int page, int size, String sort) {
        String effectiveSort = (sort != null && !sort.isBlank()) ? sort : DEFAULT_SORT;
        if (filter.search() != null && !filter.search().isBlank()) {
            return employeeRepository.search(filter.filialeId(), filter.search(), page, size, effectiveSort);
        }
        if (filter.departmentId() != null) {
            return employeeRepository.findByFilialeIdAndDepartmentId(filter.filialeId(), filter.departmentId(), page, size, effectiveSort);
        }
        if (filter.status() != null) {
            return employeeRepository.findByFilialeIdAndStatus(filter.filialeId(), filter.status(), page, size, effectiveSort);
        }
        if (filter.contractType() != null) {
            return employeeRepository.findByFilialeIdAndContractType(filter.filialeId(), filter.contractType(), page, size, effectiveSort);
        }
        return employeeRepository.findByFilialeId(filter.filialeId(), page, size, effectiveSort);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CareerHistory> listCareerHistory(UUID employeeId, UUID filialeId) {
        employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));
        return careerHistoryRepository.findByEmployeeId(employeeId);
    }

    @Override
    @Transactional
    public CareerHistory promote(PromoteCommand command) {
        Employee employee = employeeRepository.findByIdAndFilialeId(command.employeeId(), command.filialeId())
                .orElseThrow(() -> new EmployeeNotFoundException(command.employeeId().toString()));

        CareerHistory history = employee.promote(command.newPositionId(), command.newDepartmentId(), command.approvedBy());
        employeeRepository.save(employee);
        CareerHistory saved = careerHistoryRepository.save(history);
        log.info("Employee {} promoted to position {}", command.employeeId(), command.newPositionId());
        return saved;
    }

    @Override
    @Transactional
    public CareerHistory transfer(TransferCommand command) {
        Employee employee = employeeRepository.findById(command.employeeId())
                .orElseThrow(() -> new EmployeeNotFoundException(command.employeeId().toString()));

        CareerHistory history = employee.transfer(command.newFilialeId(), command.newDepartmentId(),
                command.newPositionId(), command.approvedBy());
        employeeRepository.save(employee);
        CareerHistory saved = careerHistoryRepository.save(history);
        log.info("Employee {} transferred to filiale {}", command.employeeId(), command.newFilialeId());
        return saved;
    }

    @Override
    @Transactional
    public CareerHistory changeContract(ChangeContractCommand command) {
        Employee employee = employeeRepository.findByIdAndFilialeId(command.employeeId(), command.filialeId())
                .orElseThrow(() -> new EmployeeNotFoundException(command.employeeId().toString()));

        CareerHistory history = employee.changeContract(command.newContractType(), command.newEndDate(), command.approvedBy());
        employeeRepository.save(employee);
        return careerHistoryRepository.save(history);
    }

    @Override
    @Transactional
    public CareerHistory suspend(UUID employeeId, UUID filialeId, UUID approvedBy) {
        Employee employee = employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));

        CareerHistory history = employee.suspend(approvedBy);
        employeeRepository.save(employee);
        return careerHistoryRepository.save(history);
    }

    @Override
    @Transactional
    public CareerHistory goOnLeave(UUID employeeId, UUID filialeId, UUID approvedBy) {
        Employee employee = employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));

        CareerHistory history = employee.goOnLeave(approvedBy);
        employeeRepository.save(employee);
        return careerHistoryRepository.save(history);
    }

    @Override
    @Transactional
    public CareerHistory returnFromLeave(UUID employeeId, UUID filialeId, UUID approvedBy) {
        Employee employee = employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));

        CareerHistory history = employee.returnFromLeave(approvedBy);
        employeeRepository.save(employee);
        return careerHistoryRepository.save(history);
    }

    @Override
    @Transactional
    public CareerHistory endProbation(UUID employeeId, UUID filialeId, UUID approvedBy) {
        Employee employee = employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));

        CareerHistory history = employee.endProbation(approvedBy);
        employeeRepository.save(employee);
        return careerHistoryRepository.save(history);
    }

    @Override
    @Transactional
    public CareerHistory terminate(TerminateCommand command) {
        Employee employee = employeeRepository.findByIdAndFilialeId(command.employeeId(), command.filialeId())
                .orElseThrow(() -> new EmployeeNotFoundException(command.employeeId().toString()));

        CareerHistory history = employee.terminate(command.terminationDate(), command.terminationReason(),
                command.changeType(), command.approvedBy());
        employeeRepository.save(employee);
        CareerHistory saved = careerHistoryRepository.save(history);
        log.info("Employee {} terminated with type {}", command.employeeId(), command.changeType());
        return saved;
    }

    @Override
    @Transactional
    public void updatePhoto(UUID employeeId, UUID filialeId, String photoUrl, UUID updatedBy) {
        Employee employee = employeeRepository.findByIdAndFilialeId(employeeId, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId.toString()));

        Employee updated = employee.toBuilder()
                .photoUrl(photoUrl)
                .updatedAt(LocalDateTime.now())
                .updatedBy(updatedBy)
                .build();

        employeeRepository.save(updated);
    }

    @Override
    @Transactional
    public void delete(UUID id, UUID filialeId) {
        employeeRepository.findByIdAndFilialeId(id, filialeId)
                .orElseThrow(() -> new EmployeeNotFoundException(id.toString()));

        employeeRepository.delete(id);
        log.info("Employee {} deleted from filiale {}", id, filialeId);
    }
}
