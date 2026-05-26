package com.menko.rh.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Getter
@Builder
public class Role {

    private final UUID id;
    private final String nom;
    private final String description;
    private final LocalDateTime createdAt;
    private Set<Permission> permissions;

    public boolean hasPermission(String permissionCode) {
        if (permissions == null) return false;
        return permissions.stream()
                .anyMatch(p -> p.getCode().equals(permissionCode));
    }
}
