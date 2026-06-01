package com.menko.rh.domain.model;

public record AgePyramidEntry(
        String ageRange,
        long maleCount,
        long femaleCount,
        long total
) {}
