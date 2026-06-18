package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class InternshipAgreement {

    private final UUID             id;
    private final UUID             filialeId;
    private final UUID             departmentId;
    private final String           studentFirstName;
    private final String           studentLastName;
    private final String           studentEmail;
    private final String           studentPhone;
    private final String           school;
    private final String           schoolTutor;
    private final UUID             companyTutorId;
    private final String           subject;
    private final LocalDate        startDate;
    private final LocalDate        endDate;
    private final InternshipStatus status;
    private final UUID             convertedEmployeeId;
    private final UUID             createdBy;
    private final LocalDateTime    createdAt;
    private final LocalDateTime    updatedAt;

    // Champs CDC (conformité réglementaire)
    private final String           residenceAddress;
    private final String           nationality;
    private final LocalDate        dateOfBirth;
    private final GenderType       gender;
    private final String           qualification;
    private final String           contractReference;
    private final BigDecimal       stipend;
    private final String           observations;
}
