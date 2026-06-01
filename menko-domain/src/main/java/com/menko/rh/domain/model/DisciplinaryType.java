package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class DisciplinaryType {

    private final UUID                    id;
    private final String                  name;
    private final DisciplinarySanctionCode code;
    private final String                  description;
    private final int                     legalDelayDays;
    private final boolean                 active;
}
