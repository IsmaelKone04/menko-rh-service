package com.menko.rh.domain.model;

import com.menko.rh.domain.exception.InvalidContractException;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class Employee {

    private final UUID id;
    private final UUID userId;
    private UUID filialeId;
    private UUID departmentId;
    private UUID positionId;
    private UUID managerId;

    // Identification
    private final String employeeNumber;

    // Informations personnelles
    private final String firstName;
    private final String lastName;
    private final LocalDate dateOfBirth;
    private final GenderType gender;
    private final String nationality;
    private final String nationalId;
    private final String cnpsNumber;

    // Contact
    private final String professionalEmail;
    private final String personalEmail;
    private final String phonePrimary;
    private final String phoneSecondary;
    private final String address;
    private final String city;
    private final String country;

    // Qualification académique
    private QualificationLevel qualificationLevel;

    // Emploi
    private final LocalDate hireDate;
    private ContractType contractType;
    private final LocalDate contractStartDate;
    private LocalDate contractEndDate;
    private LocalDate probationEndDate;
    private EmploymentStatus employmentStatus;
    private LocalDate terminationDate;
    private String terminationReason;

    // Photo
    private String photoUrl;

    // Audit
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private final UUID createdBy;
    private UUID updatedBy;

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public boolean isActive() {
        return employmentStatus == EmploymentStatus.ACTIVE
                || employmentStatus == EmploymentStatus.PROBATION;
    }

    public boolean isOnProbation() {
        return employmentStatus == EmploymentStatus.PROBATION;
    }

    public boolean isTerminated() {
        return employmentStatus == EmploymentStatus.RESIGNED
                || employmentStatus == EmploymentStatus.TERMINATED;
    }

    public boolean canRequestLeave() {
        return employmentStatus == EmploymentStatus.ACTIVE
                || employmentStatus == EmploymentStatus.PROBATION;
    }

    public boolean hasCddEndDate() {
        return contractEndDate != null;
    }

    public CareerHistory promote(UUID newPositionId, UUID newDepartmentId, UUID approvedBy) {
        CareerHistory history = CareerHistory.builder()
                .id(UUID.randomUUID())
                .employeeId(this.id)
                .changeType(CareerChangeType.PROMOTION)
                .effectiveDate(LocalDate.now())
                .filialeFromId(this.filialeId)
                .departmentFromId(this.departmentId)
                .positionFromId(this.positionId)
                .contractTypeFrom(this.contractType)
                .employmentStatusFrom(this.employmentStatus)
                .filialeToId(this.filialeId)
                .departmentToId(newDepartmentId != null ? newDepartmentId : this.departmentId)
                .positionToId(newPositionId)
                .contractTypeTo(this.contractType)
                .employmentStatusTo(this.employmentStatus)
                .approvedBy(approvedBy)
                .createdAt(LocalDateTime.now())
                .createdBy(approvedBy)
                .build();

        this.positionId = newPositionId;
        if (newDepartmentId != null) this.departmentId = newDepartmentId;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = approvedBy;
        return history;
    }

    public CareerHistory transfer(UUID newFilialeId, UUID newDepartmentId, UUID newPositionId, UUID approvedBy) {
        CareerHistory history = CareerHistory.builder()
                .id(UUID.randomUUID())
                .employeeId(this.id)
                .changeType(CareerChangeType.TRANSFER)
                .effectiveDate(LocalDate.now())
                .filialeFromId(this.filialeId)
                .departmentFromId(this.departmentId)
                .positionFromId(this.positionId)
                .contractTypeFrom(this.contractType)
                .employmentStatusFrom(this.employmentStatus)
                .filialeToId(newFilialeId)
                .departmentToId(newDepartmentId)
                .positionToId(newPositionId)
                .contractTypeTo(this.contractType)
                .employmentStatusTo(this.employmentStatus)
                .approvedBy(approvedBy)
                .createdAt(LocalDateTime.now())
                .createdBy(approvedBy)
                .build();

        this.filialeId = newFilialeId;
        this.departmentId = newDepartmentId;
        this.positionId = newPositionId;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = approvedBy;
        return history;
    }

    public CareerHistory changeContract(ContractType newContractType, LocalDate newEndDate, UUID approvedBy) {
        if (newContractType == ContractType.CDD && newEndDate == null) {
            throw new InvalidContractException("Un CDD doit avoir une date de fin de contrat");
        }

        CareerHistory history = CareerHistory.builder()
                .id(UUID.randomUUID())
                .employeeId(this.id)
                .changeType(CareerChangeType.CONTRACT_CHANGE)
                .effectiveDate(LocalDate.now())
                .filialeFromId(this.filialeId)
                .departmentFromId(this.departmentId)
                .positionFromId(this.positionId)
                .contractTypeFrom(this.contractType)
                .employmentStatusFrom(this.employmentStatus)
                .filialeToId(this.filialeId)
                .departmentToId(this.departmentId)
                .positionToId(this.positionId)
                .contractTypeTo(newContractType)
                .employmentStatusTo(this.employmentStatus)
                .approvedBy(approvedBy)
                .createdAt(LocalDateTime.now())
                .createdBy(approvedBy)
                .build();

        this.contractType = newContractType;
        this.contractEndDate = newEndDate;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = approvedBy;
        return history;
    }

    public CareerHistory suspend(UUID approvedBy) {
        CareerHistory history = buildStatusChangeHistory(EmploymentStatus.SUSPENDED, approvedBy);
        this.employmentStatus = EmploymentStatus.SUSPENDED;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = approvedBy;
        return history;
    }

    public CareerHistory goOnLeave(UUID approvedBy) {
        CareerHistory history = buildStatusChangeHistory(EmploymentStatus.ON_LEAVE, approvedBy);
        this.employmentStatus = EmploymentStatus.ON_LEAVE;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = approvedBy;
        return history;
    }

    public CareerHistory returnFromLeave(UUID approvedBy) {
        CareerHistory history = buildStatusChangeHistory(EmploymentStatus.ACTIVE, approvedBy);
        this.employmentStatus = EmploymentStatus.ACTIVE;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = approvedBy;
        return history;
    }

    public CareerHistory endProbation(UUID approvedBy) {
        CareerHistory history = buildStatusChangeHistory(EmploymentStatus.ACTIVE, approvedBy);
        this.employmentStatus = EmploymentStatus.ACTIVE;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = approvedBy;
        return history;
    }

    public CareerHistory terminate(LocalDate date, String reason, CareerChangeType changeType, UUID approvedBy) {
        EmploymentStatus newStatus = changeType == CareerChangeType.TERMINATION
                ? EmploymentStatus.TERMINATED
                : EmploymentStatus.RESIGNED;

        CareerHistory history = CareerHistory.builder()
                .id(UUID.randomUUID())
                .employeeId(this.id)
                .changeType(changeType)
                .effectiveDate(date)
                .filialeFromId(this.filialeId)
                .departmentFromId(this.departmentId)
                .positionFromId(this.positionId)
                .contractTypeFrom(this.contractType)
                .employmentStatusFrom(this.employmentStatus)
                .filialeToId(this.filialeId)
                .departmentToId(this.departmentId)
                .positionToId(this.positionId)
                .contractTypeTo(this.contractType)
                .employmentStatusTo(newStatus)
                .notes(reason)
                .approvedBy(approvedBy)
                .createdAt(LocalDateTime.now())
                .createdBy(approvedBy)
                .build();

        this.employmentStatus = newStatus;
        this.terminationDate = date;
        this.terminationReason = reason;
        this.updatedAt = LocalDateTime.now();
        this.updatedBy = approvedBy;
        return history;
    }

    private CareerHistory buildStatusChangeHistory(EmploymentStatus newStatus, UUID approvedBy) {
        return CareerHistory.builder()
                .id(UUID.randomUUID())
                .employeeId(this.id)
                .changeType(CareerChangeType.STATUS_CHANGE)
                .effectiveDate(LocalDate.now())
                .filialeFromId(this.filialeId)
                .departmentFromId(this.departmentId)
                .positionFromId(this.positionId)
                .contractTypeFrom(this.contractType)
                .employmentStatusFrom(this.employmentStatus)
                .filialeToId(this.filialeId)
                .departmentToId(this.departmentId)
                .positionToId(this.positionId)
                .contractTypeTo(this.contractType)
                .employmentStatusTo(newStatus)
                .approvedBy(approvedBy)
                .createdAt(LocalDateTime.now())
                .createdBy(approvedBy)
                .build();
    }
}
