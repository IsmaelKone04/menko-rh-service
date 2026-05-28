package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class SkillResponse {
    private final UUID          id;
    private final UUID          categoryId;
    private final String        code;
    private final String        label;
    private final String        description;
    private final boolean       active;
    private final LocalDateTime createdAt;
}
