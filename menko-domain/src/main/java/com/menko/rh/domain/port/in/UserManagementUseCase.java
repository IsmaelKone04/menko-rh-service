package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.User;

import java.util.List;
import java.util.UUID;

public interface UserManagementUseCase {

    record CreateUserCommand(
            String email,
            String firstName,
            String lastName,
            String phoneNumber,
            UUID filialeId,
            UUID roleId,
            UUID roleFiliale,
            UUID createdBy
    ) {}

    record UpdateUserCommand(
            UUID userId,
            String firstName,
            String lastName,
            String phoneNumber,
            String preferredLocale,
            UUID updatedBy
    ) {}

    record UpdateProfileCommand(
            UUID userId,
            String firstName,
            String lastName,
            String phoneNumber,
            String preferredLocale
    ) {}

    record UserPage(List<User> content, long totalElements, int totalPages, int page, int size) {}

    User createUser(CreateUserCommand command);

    User updateUser(UpdateUserCommand command);

    User updateProfile(UpdateProfileCommand command);

    User getById(UUID userId);

    UserPage listUsers(UUID filialeId, String search, int page, int size);

    void activateUser(UUID userId, UUID actorId);

    void deactivateUser(UUID userId, UUID actorId);

    void unlockUser(UUID userId, UUID actorId);
}
