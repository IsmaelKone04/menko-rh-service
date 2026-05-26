package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.Role;
import com.menko.rh.domain.model.UserRole;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRoleRepositoryPort {

    UserRole save(UserRole userRole);

    List<UserRole> findByUserId(UUID userId);

    Optional<Role> findRoleByNom(String nom);

    List<Role> findAllRoles();

    List<com.menko.rh.domain.model.Permission> findAllPermissions();

    void deleteByUserIdAndRoleId(UUID userId, UUID roleId);
}
