package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class SafetySheet {
    private UUID    id;
    private UUID    positionId;
    private UUID    filialeId;
    private String  title;
    private String  risks;
    private String  protectiveEquipment;
    private String  emergencyProcedures;
    private String  specificInstructions;
    private int     version;
    private boolean active;
    private UUID    createdBy;
    private Instant createdAt;
    private Instant updatedAt;
}
