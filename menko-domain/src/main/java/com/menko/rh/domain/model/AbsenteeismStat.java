package com.menko.rh.domain.model;

public record AbsenteeismStat(
        int year,
        int month,
        long totalTheoreticalDays,
        long absentDays,
        double absenteeismRate
) {}
