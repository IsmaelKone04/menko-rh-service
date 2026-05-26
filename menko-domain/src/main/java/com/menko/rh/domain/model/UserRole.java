package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class UserRole {

    private final UUID id;
    private final UUID userId;
    private final UUID roleId;
    private final UUID filialeId;
    private final UUID grantedBy;
    private final LocalDateTime grantedAt;
    private Role role;
}
