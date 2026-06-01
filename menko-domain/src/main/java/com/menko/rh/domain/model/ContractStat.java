package com.menko.rh.domain.model;

public record ContractStat(
        String contractType,
        long count,
        double percentage
) {}
