package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.MedicalVisitResult;
import com.menko.rh.domain.model.MedicalVisitType;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder
public class MedicalVisitResponse {
    private UUID               id;
    private UUID               employeeId;
    private UUID               filialeId;
    private LocalDate          visitDate;
    private MedicalVisitType   visitType;
    private MedicalVisitResult result;
    private String             doctorName;
    private LocalDate          nextVisitDate;
    private String             restrictions;
    private String             notes;
    private UUID               createdBy;
    private Instant            createdAt;
    private Instant            updatedAt;
}
