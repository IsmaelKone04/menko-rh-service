package com.menko.rh.domain.valueobject;

import java.util.List;
import java.util.UUID;

/**
 * Résultat du gap analysis : compétences requises par le poste vs acquises par l'employé.
 * gap = requiredLevel - currentLevel (0 = objectif atteint, positif = manque, négatif = dépassement).
 */
public record GapAnalysis(
        UUID          employeeId,
        UUID          positionId,
        List<GapItem> items,
        double        coveragePercent
) {
    public record GapItem(
            UUID   skillId,
            String skillCode,
            String skillLabel,
            int    requiredLevel,
            int    currentLevel,
            int    gap,
            boolean acquired
    ) {}
}
