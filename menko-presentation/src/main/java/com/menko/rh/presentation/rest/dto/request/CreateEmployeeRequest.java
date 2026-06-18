package com.menko.rh.presentation.rest.dto.request;

import com.menko.rh.domain.model.ContractType;
import com.menko.rh.domain.model.GenderType;
import com.menko.rh.domain.model.QualificationLevel;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.UUID;

public record CreateEmployeeRequest(
        UUID userId,

        @NotNull(message = "Le département est obligatoire")
        UUID departmentId,

        @NotNull(message = "Le poste est obligatoire")
        UUID positionId,

        UUID managerId,

        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 100)
        String firstName,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 100)
        String lastName,

        @NotNull(message = "La date de naissance est obligatoire")
        @Past(message = "La date de naissance doit être dans le passé")
        LocalDate dateOfBirth,

        @NotNull(message = "Le genre est obligatoire")
        GenderType gender,

        @Size(max = 100)
        String nationality,

        QualificationLevel qualificationLevel,

        @Size(max = 50)
        String nationalId,

        @Size(max = 50)
        String cnpsNumber,

        @NotBlank(message = "L'email professionnel est obligatoire")
        @Email(message = "Format email invalide")
        @Size(max = 150)
        String professionalEmail,

        @Email(message = "Format email invalide")
        @Size(max = 150)
        String personalEmail,

        @NotBlank(message = "Le téléphone principal est obligatoire")
        @Size(max = 20)
        String phonePrimary,

        @Size(max = 20)
        String phoneSecondary,

        @Size(max = 255)
        String address,

        @Size(max = 100)
        String city,

        @Size(max = 100)
        String country,

        @NotNull(message = "La date d'embauche est obligatoire")
        LocalDate hireDate,

        @NotNull(message = "Le type de contrat est obligatoire")
        ContractType contractType,

        @NotNull(message = "La date de début de contrat est obligatoire")
        LocalDate contractStartDate,

        LocalDate contractEndDate,

        LocalDate probationEndDate
) {}
