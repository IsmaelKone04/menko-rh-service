package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface EmployeeUseCase {

    record CreateEmployeeCommand(
            UUID userId,
            UUID filialeId,
            UUID departmentId,
            UUID positionId,
            UUID managerId,
            String firstName,
            String lastName,
            LocalDate dateOfBirth,
            GenderType gender,
            String nationality,
            QualificationLevel qualificationLevel,
            String nationalId,
            String cnpsNumber,
            String professionalEmail,
            String personalEmail,
            String phonePrimary,
            String phoneSecondary,
            String address,
            String city,
            String country,
            LocalDate hireDate,
            ContractType contractType,
            LocalDate contractStartDate,
            LocalDate contractEndDate,
            LocalDate probationEndDate
    ) {}

    record UpdateEmployeeCommand(
            UUID id,
            UUID filialeId,
            String firstName,
            String lastName,
            LocalDate dateOfBirth,
            GenderType gender,
            String nationality,
            QualificationLevel qualificationLevel,
            String nationalId,
            String cnpsNumber,
            String personalEmail,
            String phonePrimary,
            String phoneSecondary,
            String address,
            String city,
            String country,
            UUID updatedBy
    ) {}

    record PromoteCommand(
            UUID employeeId,
            UUID filialeId,
            UUID newPositionId,
            UUID newDepartmentId,
            UUID approvedBy
    ) {}

    record TransferCommand(
            UUID employeeId,
            UUID newFilialeId,
            UUID newDepartmentId,
            UUID newPositionId,
            UUID approvedBy
    ) {}

    record ChangeContractCommand(
            UUID employeeId,
            UUID filialeId,
            ContractType newContractType,
            LocalDate newEndDate,
            UUID approvedBy
    ) {}

    record TerminateCommand(
            UUID employeeId,
            UUID filialeId,
            LocalDate terminationDate,
            String terminationReason,
            CareerChangeType changeType,
            UUID approvedBy
    ) {}

    record EmployeeFilter(
            UUID filialeId,
            UUID departmentId,
            UUID positionId,
            EmploymentStatus status,
            ContractType contractType,
            String search
    ) {}

    Employee createEmployee(CreateEmployeeCommand command);

    Employee updateEmployee(UpdateEmployeeCommand command);

    Employee getById(UUID id, UUID filialeId);

    PagedResult<Employee> listByFiliale(EmployeeFilter filter, int page, int size, String sort);

    List<CareerHistory> listCareerHistory(UUID employeeId, UUID filialeId);

    CareerHistory promote(PromoteCommand command);

    CareerHistory transfer(TransferCommand command);

    CareerHistory changeContract(ChangeContractCommand command);

    CareerHistory suspend(UUID employeeId, UUID filialeId, UUID approvedBy);

    CareerHistory goOnLeave(UUID employeeId, UUID filialeId, UUID approvedBy);

    CareerHistory returnFromLeave(UUID employeeId, UUID filialeId, UUID approvedBy);

    CareerHistory endProbation(UUID employeeId, UUID filialeId, UUID approvedBy);

    CareerHistory terminate(TerminateCommand command);

    void updatePhoto(UUID employeeId, UUID filialeId, String photoUrl, UUID updatedBy);

    void delete(UUID id, UUID filialeId);
}
