package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class Skill {

    private final UUID          id;
    private final UUID          categoryId;
    private final String        code;
    private final String        label;
    private final String        description;
    private final boolean       active;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
}
