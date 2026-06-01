package com.menko.rh.domain.model;

import java.util.UUID;

public record HeadcountStat(
        UUID departmentId,
        String departmentName,
        long count,
        long activeCount
) {}
