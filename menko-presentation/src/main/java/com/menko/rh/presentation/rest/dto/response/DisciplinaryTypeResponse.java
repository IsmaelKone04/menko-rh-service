package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.DisciplinarySanctionCode;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class DisciplinaryTypeResponse {
    private UUID id;
    private String name;
    private DisciplinarySanctionCode code;
    private String description;
    private int legalDelayDays;
    private boolean active;
}
