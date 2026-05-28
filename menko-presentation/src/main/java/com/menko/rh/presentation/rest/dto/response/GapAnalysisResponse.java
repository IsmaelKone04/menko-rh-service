package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class GapAnalysisResponse {

    private final UUID          employeeId;
    private final UUID          positionId;
    private final double        coveragePercent;
    private final int           totalRequired;
    private final int           met;
    private final List<GapItem> items;

    @Getter
    @Builder
    public static class GapItem {
        private final UUID    skillId;
        private final String  skillCode;
        private final String  skillLabel;
        private final int     requiredLevel;
        private final int     currentLevel;
        private final int     gap;
        private final boolean acquired;
        private final String  status;
    }
}
