package com.menko.rh.presentation.rest.dto.response;

import com.menko.rh.domain.model.SkillType;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class SkillCategoryResponse {
    private final UUID      id;
    private final String    code;
    private final String    label;
    private final SkillType type;
    private final String    description;
    private final boolean   active;
}
