package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class RoleResponse {
    private final UUID id;
    private final String nom;
    private final String description;
    private final List<PermissionResponse> permissions;
}
