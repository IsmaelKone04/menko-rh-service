package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
public class Department {

    private final UUID id;
    private final UUID filialeId;
    private final UUID parentId;
    private UUID managerUserId;
    private final String nom;
    private final String code;
    private final String description;
    private boolean active;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private final UUID createdBy;
    private UUID updatedBy;

    public boolean hasParent() {
        return parentId != null;
    }

    public boolean hasManager() {
        return managerUserId != null;
    }

    public void assignManager(UUID userId, UUID updatedByUserId) {
        this.managerUserId = userId;
        this.updatedBy = updatedByUserId;
        this.updatedAt = LocalDateTime.now();
    }

    public void activate(UUID updatedByUserId) {
        this.active = true;
        this.updatedBy = updatedByUserId;
        this.updatedAt = LocalDateTime.now();
    }

    public void deactivate(UUID updatedByUserId) {
        this.active = false;
        this.updatedBy = updatedByUserId;
        this.updatedAt = LocalDateTime.now();
    }
}
