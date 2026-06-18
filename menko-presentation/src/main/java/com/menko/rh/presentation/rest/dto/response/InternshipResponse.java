package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.GenderType;
import com.menko.rh.domain.model.InternshipStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class InternshipResponse {
    private UUID             id;
    private UUID             filialeId;
    private UUID             departmentId;
    private String           studentFirstName;
    private String           studentLastName;
    private String           studentEmail;
    private String           studentPhone;
    private String           school;
    private String           schoolTutor;
    private UUID             companyTutorId;
    private String           subject;
    private LocalDate        startDate;
    private LocalDate        endDate;
    private InternshipStatus status;
    private UUID             convertedEmployeeId;
    private UUID             createdBy;
    private LocalDateTime    createdAt;
    private LocalDateTime    updatedAt;
    private String           residenceAddress;
    private String           nationality;
    private LocalDate        dateOfBirth;
    private GenderType       gender;
    private String           qualification;
    private String           contractReference;
    private BigDecimal       stipend;
    private String           observations;
}
