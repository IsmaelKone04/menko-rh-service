package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class MedicalVisit {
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
