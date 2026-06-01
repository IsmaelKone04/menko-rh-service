package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder
public class HolidayResponse {
    private final UUID      id;
    private final UUID      filialeId;
    private final LocalDate date;
    private final String    label;
    private final boolean   recurring;
    private final boolean   active;
}
