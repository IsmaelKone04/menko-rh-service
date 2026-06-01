package com.menko.rh.domain.model;

public record GenderStat(
        String gender,
        long count,
        double percentage
) {}
