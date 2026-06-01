package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class WorkAccident {
    private UUID               id;
    private UUID               employeeId;
    private UUID               filialeId;
    private LocalDate          accidentDate;
    private LocalDate          declarationDate;
    private String             description;
    private AccidentSeverity   severity;
    private int                workStoppageDays;
    private String             witnessNames;
    private String             location;
    private boolean            cnpsDeclared;
    private LocalDate          cnpsDeclarationDate;
    private WorkAccidentStatus status;
    private UUID               createdBy;
    private Instant            createdAt;
    private Instant            updatedAt;
}
