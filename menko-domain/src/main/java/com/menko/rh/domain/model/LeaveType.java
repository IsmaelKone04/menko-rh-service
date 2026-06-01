package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class LeaveType {

    private final UUID    id;
    private final String  code;
    private final String  label;
    private final boolean paid;
    private final boolean requiresMedicalCertificate;
    private final Integer maxDaysPerYear;
    private final int     defaultDays;
    private final boolean active;
}
