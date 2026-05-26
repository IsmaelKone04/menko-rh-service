package com.menko.rh.presentation.rest.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class UserResponse {
    private final UUID id;
    private final String email;
    private final String firstName;
    private final String lastName;
    private final String fullName;
    private final String phoneNumber;
    private final String avatarUrl;
    private final String preferredLocale;
    private final UUID filialeId;
    private final boolean active;
    private final boolean emailVerified;
    private final boolean locked;
    private final LocalDateTime lockedUntil;
    private final LocalDateTime lastLoginAt;
    private final boolean mustChangePassword;
    private final LocalDateTime createdAt;
    private final List<String> roles;
    private final List<String> permissions;
}
