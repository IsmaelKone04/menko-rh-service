package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.ContractType;
import com.menko.rh.domain.model.EmploymentStatus;
import com.menko.rh.domain.model.GenderType;
import com.menko.rh.domain.model.QualificationLevel;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class EmployeeResponse {
    private final UUID id;
    private final UUID userId;
    private final UUID filialeId;
    private final UUID departmentId;
    private final UUID positionId;
    private final UUID managerId;
    private final String employeeNumber;

    private final String firstName;
    private final String lastName;
    private final String fullName;
    private final LocalDate dateOfBirth;
    private final GenderType gender;
    private final String nationality;
    private final QualificationLevel qualificationLevel;
    private final String nationalId;
    private final String cnpsNumber;

    private final String professionalEmail;
    private final String personalEmail;
    private final String phonePrimary;
    private final String phoneSecondary;
    private final String address;
    private final String city;
    private final String country;

    private final LocalDate hireDate;
    private final ContractType contractType;
    private final LocalDate contractStartDate;
    private final LocalDate contractEndDate;
    private final LocalDate probationEndDate;
    private final EmploymentStatus employmentStatus;
    private final LocalDate terminationDate;
    private final String terminationReason;

    private final String photoUrl;

    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
}
