package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class ObjectiveProgress {

    private final UUID          id;
    private final UUID          objectiveId;
    private final String        note;
    private final int           progressPct;
    private final UUID          notedBy;
    private final LocalDateTime notedAt;
}
