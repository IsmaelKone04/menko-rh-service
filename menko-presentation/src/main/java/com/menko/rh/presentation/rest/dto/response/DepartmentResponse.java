package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class DepartmentResponse {
    private final UUID id;
    private final UUID filialeId;
    private final UUID parentId;
    private final UUID managerUserId;
    private final String nom;
    private final String code;
    private final String description;
    private final boolean active;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
}
