package com.menko.rh.domain.model;

import java.util.UUID;

public record PositionRequiredSkill(
        UUID positionId,
        UUID skillId,
        int  requiredLevel
) {}
