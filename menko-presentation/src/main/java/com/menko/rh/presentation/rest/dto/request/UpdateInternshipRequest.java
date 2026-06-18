package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.GenderType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record UpdateInternshipRequest(
        String studentEmail,
        @Size(max = 30) String studentPhone,
        @Size(max = 200) String school,
        @Size(max = 200) String schoolTutor,
        UUID companyTutorId,
        @Size(max = 500) String subject,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        String residenceAddress,
        @Size(max = 100) String nationality,
        LocalDate dateOfBirth,
        GenderType gender,
        @Size(max = 255) String qualification,
        BigDecimal stipend,
        String observations
) {}
