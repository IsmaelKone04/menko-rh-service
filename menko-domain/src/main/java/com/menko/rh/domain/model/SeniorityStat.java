package com.menko.rh.domain.model;

public record SeniorityStat(
        String seniorityRange,
        long count,
        double percentage
) {}
