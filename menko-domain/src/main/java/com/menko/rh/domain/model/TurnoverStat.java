package com.menko.rh.domain.model;

public record TurnoverStat(
        int year,
        int month,
        long departures,
        long arrivals,
        long averageHeadcount,
        double turnoverRate
) {}
