package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class Holiday {

    private final UUID      id;
    private final UUID      filialeId;
    private final LocalDate date;
    private final String    label;
    private final boolean   recurring;
    private final boolean   active;
}
