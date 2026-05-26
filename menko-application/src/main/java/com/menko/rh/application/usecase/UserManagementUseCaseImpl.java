package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.FilialeNotFoundException;
import com.menko.rh.domain.exception.UserAlreadyExistsException;
import com.menko.rh.domain.exception.UserNotFoundException;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.UserManagementUseCase;
import com.menko.rh.domain.port.out.*;
import com.menko.rh.domain.valueobject.TokenFamily;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserManagementUseCaseImpl implements UserManagementUseCase {

    private final UserRepositoryPort userRepository;
    private final UserRoleRepositoryPort userRoleRepository;
    private final FilialeRepositoryPort filialeRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final NotificationPort notificationPort;
    private final AuditLogRepositoryPort auditLogRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    @Transactional
    public User createUser(CreateUserCommand command) {
        if (userRepository.existsByEmail(command.email().toLowerCase())) {
            throw new UserAlreadyExistsException(command.email());
        }

        if (command.filialeId() != null) {
            filialeRepository.findById(command.filialeId())
                    .orElseThrow(() -> new FilialeNotFoundException(command.filialeId().toString()));
        }

        byte[] pwdBytes = new byte[12];
        secureRandom.nextBytes(pwdBytes);
        String tempPassword = Base64.getUrlEncoder().withoutPadding().encodeToString(pwdBytes);

        User user = User.builder()
                .id(UUID.randomUUID())
                .email(command.email().toLowerCase())
                .passwordHash(passwordEncoder.encode(tempPassword))
                .firstName(command.firstName())
                .lastName(command.lastName())
                .phoneNumber(command.phoneNumber())
                .filialeId(command.filialeId())
                .preferredLocale("fr")
                .active(true)
                .emailVerified(false)
                .failedAttempts(0)
                .mustChangePassword(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        user = userRepository.save(user);

        if (command.roleId() != null) {
            UserRole userRole = UserRole.builder()
                    .id(UUID.randomUUID())
                    .userId(user.getId())
                    .roleId(command.roleId())
                    .filialeId(command.roleFiliale())
                    .grantedBy(command.createdBy())
                    .grantedAt(LocalDateTime.now())
                    .build();
            userRoleRepository.save(userRole);
        }

        notificationPort.sendWelcomeEmail(user.getEmail(), user.getFullName(), tempPassword);
        log.info("User created: email={} by actor={}", user.getEmail(), command.createdBy());

        return user;
    }

    @Override
    @Transactional
    public User updateUser(UpdateUserCommand command) {
        User user = userRepository.findById(command.userId())
                .orElseThrow(() -> new UserNotFoundException(command.userId().toString()));

        User updated = user.toBuilder()
                .firstName(command.firstName())
                .lastName(command.lastName())
                .phoneNumber(command.phoneNumber())
                .preferredLocale(command.preferredLocale() != null ? command.preferredLocale() : user.getPreferredLocale())
                .updatedAt(LocalDateTime.now())
                .build();

        return userRepository.save(updated);
    }

    @Override
    @Transactional
    public User updateProfile(UpdateProfileCommand command) {
        User user = userRepository.findById(command.userId())
                .orElseThrow(() -> new UserNotFoundException(command.userId().toString()));

        User updated = user.toBuilder()
                .firstName(command.firstName())
                .lastName(command.lastName())
                .phoneNumber(command.phoneNumber())
                .preferredLocale(command.preferredLocale() != null ? command.preferredLocale() : user.getPreferredLocale())
                .updatedAt(LocalDateTime.now())
                .build();

        return userRepository.save(updated);
    }

    @Override
    public User getById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId.toString()));
    }

    @Override
    public UserPage listUsers(UUID filialeId, String search, int page, int size) {
        List<User> users;
        long total;

        if (filialeId != null) {
            users = userRepository.findByFilialeId(filialeId, search, page, size);
            total = userRepository.countByFilialeId(filialeId, search);
        } else {
            users = userRepository.findAll(search, page, size);
            total = userRepository.countAll(search);
        }

        int totalPages = size > 0 ? (int) Math.ceil((double) total / size) : 0;
        return new UserPage(users, total, totalPages, page, size);
    }

    @Override
    @Transactional
    public void activateUser(UUID userId, UUID actorId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId.toString()));
        user.activate();
        userRepository.save(user);
        log.info("User activated: userId={} by actorId={}", userId, actorId);
    }

    @Override
    @Transactional
    public void deactivateUser(UUID userId, UUID actorId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId.toString()));
        user.deactivate();
        userRepository.save(user);
        log.info("User deactivated: userId={} by actorId={}", userId, actorId);
    }

    @Override
    @Transactional
    public void unlockUser(UUID userId, UUID actorId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId.toString()));
        user.unlock();
        userRepository.save(user);
        log.info("User unlocked: userId={} by actorId={}", userId, actorId);
    }
}
