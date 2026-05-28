package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.Permission;
import com.menko.rh.domain.model.Role;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.out.UserRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.UserJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.UserJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserJpaRepository userJpaRepository;

    @Override
    public User save(User user) {
        UserJpaEntity entity = toEntity(user);
        return toDomain(userJpaRepository.save(entity));
    }

    @Override
    public Optional<User> findById(UUID id) {
        return userJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userJpaRepository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userJpaRepository.existsByEmail(email);
    }

    @Override
    public List<User> findByFilialeId(UUID filialeId, String search, int page, int size) {
        return userJpaRepository.findByFilialeIdAndSearch(
                filialeId, search,
                PageRequest.of(page, size, Sort.by("lastName").ascending()))
                .stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public long countByFilialeId(UUID filialeId, String search) {
        return userJpaRepository.findByFilialeIdAndSearch(
                filialeId, search,
                PageRequest.of(0, Integer.MAX_VALUE)).getTotalElements();
    }

    @Override
    public List<User> findAll(String search, int page, int size) {
        return userJpaRepository.findAllWithSearch(
                search, PageRequest.of(page, size, Sort.by("lastName").ascending()))
                .stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public long countAll(String search) {
        return userJpaRepository.findAllWithSearch(
                search, PageRequest.of(0, Integer.MAX_VALUE)).getTotalElements();
    }

    private User toDomain(UserJpaEntity e) {
        return User.builder()
                .id(e.getId())
                .email(e.getEmail())
                .passwordHash(e.getPasswordHash())
                .firstName(e.getFirstName())
                .lastName(e.getLastName())
                .phoneNumber(e.getPhoneNumber())
                .avatarUrl(e.getAvatarUrl())
                .preferredLocale(e.getPreferredLocale())
                .filialeId(e.getFilialeId())
                .active(e.isActive())
                .emailVerified(e.isEmailVerified())
                .failedAttempts(e.getFailedAttempts())
                .lockedUntil(e.getLockedUntil())
                .lastLoginAt(e.getLastLoginAt())
                .passwordChangedAt(e.getPasswordChangedAt())
                .mustChangePassword(e.isMustChangePassword())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private UserJpaEntity toEntity(User u) {
        return UserJpaEntity.builder()
                .id(u.getId())
                .email(u.getEmail())
                .passwordHash(u.getPasswordHash())
                .firstName(u.getFirstName())
                .lastName(u.getLastName())
                .phoneNumber(u.getPhoneNumber())
                .avatarUrl(u.getAvatarUrl())
                .preferredLocale(u.getPreferredLocale())
                .filialeId(u.getFilialeId())
                .active(u.isActive())
                .emailVerified(u.isEmailVerified())
                .failedAttempts(u.getFailedAttempts())
                .lockedUntil(u.getLockedUntil())
                .lastLoginAt(u.getLastLoginAt())
                .passwordChangedAt(u.getPasswordChangedAt())
                .mustChangePassword(u.isMustChangePassword())
                .build();
    }
}
