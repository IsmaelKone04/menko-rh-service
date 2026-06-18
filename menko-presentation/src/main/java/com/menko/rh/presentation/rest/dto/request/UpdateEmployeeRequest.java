package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.GenderType;
import com.menko.rh.domain.model.QualificationLevel;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record UpdateEmployeeRequest(
        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 100)
        String firstName,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100)
        String lastName,

        @Past(message = "La date de naissance doit être dans le passé")
        LocalDate dateOfBirth,

        GenderType gender,

        @Size(max = 100)
        String nationality,

        QualificationLevel qualificationLevel,

        @Size(max = 50)
        String nationalId,

        @Size(max = 50)
        String cnpsNumber,

        @Email(message = "Format email invalide")
        @Size(max = 150)
        String personalEmail,

        @Size(max = 20)
        String phonePrimary,

        @Size(max = 20)
        String phoneSecondary,

        @Size(max = 255)
        String address,

        @Size(max = 100)
        String city,

        @Size(max = 100)
        String country
) {}
