package com.menko.rh.domain.valueobject;

import java.time.Year;
import java.util.UUID;

/**
 * Génère un matricule à partir du format stocké dans filiale_configs.
 * Format supporté: {PREFIX}-{YEAR}-{SEQ:N} où N est le nombre de chiffres (padding).
 * Exemple: MKD-2026-0042
 */
public record MatriculeSequence(UUID filialeId, String prefix, String format, int currentValue) {

    public EmployeeNumber generate() {
        int next = currentValue + 1;
        String result = format
                .replace("{PREFIX}", prefix)
                .replace("{YEAR}", String.valueOf(Year.now().getValue()));

        // Gère {SEQ:N} avec padding dynamique
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("\\{SEQ:(\\d+)\\}")
                .matcher(result);
        if (m.find()) {
            int width = Integer.parseInt(m.group(1));
            String padded = String.format("%0" + width + "d", next);
            result = m.replaceFirst(padded);
        } else {
            result = result.replace("{SEQ}", String.valueOf(next));
        }

        return new EmployeeNumber(result);
    }

    public MatriculeSequence withNextValue() {
        return new MatriculeSequence(filialeId, prefix, format, currentValue + 1);
    }
}
