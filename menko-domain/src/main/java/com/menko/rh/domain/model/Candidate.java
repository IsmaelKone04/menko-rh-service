package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class Candidate {

    private final UUID            id;
    private final UUID            jobPostingId;
    private final UUID            filialeId;
    private final String          firstName;
    private final String          lastName;
    private final String          email;
    private final String          phone;
    private final String          cvPath;
    private final CandidateSource source;
    private final CandidateStatus status;
    private final Integer         score;
    private final String          notes;
    private final boolean         inTalentPool;
    private final LocalDateTime   createdAt;
    private final LocalDateTime   updatedAt;
}
