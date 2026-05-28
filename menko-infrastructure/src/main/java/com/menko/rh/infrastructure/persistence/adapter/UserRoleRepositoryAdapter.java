package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.Permission;
import com.menko.rh.domain.model.Role;
import com.menko.rh.domain.model.UserRole;
import com.menko.rh.domain.port.out.UserRoleRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.PermissionJpaEntity;
import com.menko.rh.infrastructure.persistence.entity.RoleJpaEntity;
import com.menko.rh.infrastructure.persistence.entity.UserJpaEntity;
import com.menko.rh.infrastructure.persistence.entity.UserRoleJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.PermissionJpaRepository;
import com.menko.rh.infrastructure.persistence.repository.RoleJpaRepository;
import com.menko.rh.infrastructure.persistence.repository.UserJpaRepository;
import com.menko.rh.infrastructure.persistence.repository.UserRoleJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UserRoleRepositoryAdapter implements UserRoleRepositoryPort {

    private final UserRoleJpaRepository userRoleJpaRepository;
    private final RoleJpaRepository roleJpaRepository;
    private final PermissionJpaRepository permissionJpaRepository;
    private final UserJpaRepository userJpaRepository;

    @Override
    public UserRole save(UserRole userRole) {
        UserJpaEntity userRef = userJpaRepository.getReferenceById(userRole.getUserId());
        RoleJpaEntity roleRef = roleJpaRepository.getReferenceById(userRole.getRoleId());

        UserRoleJpaEntity entity = UserRoleJpaEntity.builder()
                .id(userRole.getId())
                .user(userRef)
                .role(roleRef)
                .filialeId(userRole.getFilialeId())
                .grantedBy(userRole.getGrantedBy())
                .build();

        UserRoleJpaEntity saved = userRoleJpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<UserRole> findByUserId(UUID userId) {
        return userRoleJpaRepository.findByUserIdWithRole(userId)
                .stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<Role> findRoleByNom(String nom) {
        return roleJpaRepository.findByNom(nom).map(this::roleToDomain);
    }

    @Override
    public List<Role> findAllRoles() {
        return roleJpaRepository.findAll().stream().map(this::roleToDomain).collect(Collectors.toList());
    }

    @Override
    public List<Permission> findAllPermissions() {
        return permissionJpaRepository.findAll().stream().map(this::permToDomain).collect(Collectors.toList());
    }

    @Override
    public void deleteByUserIdAndRoleId(UUID userId, UUID roleId) {
        userRoleJpaRepository.deleteByUserIdAndRoleId(userId, roleId);
    }

    private UserRole toDomain(UserRoleJpaEntity e) {
        return UserRole.builder()
                .id(e.getId())
                .userId(e.getUser().getId())
                .roleId(e.getRole().getId())
                .filialeId(e.getFilialeId())
                .grantedBy(e.getGrantedBy())
                .grantedAt(e.getGrantedAt())
                .role(roleToDomain(e.getRole()))
                .build();
    }

    private Role roleToDomain(RoleJpaEntity e) {
        Set<Permission> permissions = e.getPermissions() == null ? Set.of() :
                e.getPermissions().stream().map(this::permToDomain).collect(Collectors.toSet());
        return Role.builder()
                .id(e.getId())
                .nom(e.getNom())
                .description(e.getDescription())
                .createdAt(e.getCreatedAt())
                .permissions(permissions)
                .build();
    }

    private Permission permToDomain(PermissionJpaEntity e) {
        return Permission.builder()
                .id(e.getId())
                .code(e.getCode())
                .description(e.getDescription())
                .module(e.getModule())
                .build();
    }
}
