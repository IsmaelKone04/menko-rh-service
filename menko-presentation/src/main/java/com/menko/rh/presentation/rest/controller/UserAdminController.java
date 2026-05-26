package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.PasswordResetUseCase;
import com.menko.rh.domain.port.in.UserManagementUseCase;
import com.menko.rh.domain.port.out.UserRoleRepositoryPort;
import com.menko.rh.presentation.rest.dto.request.CreateUserRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateUserRequest;
import com.menko.rh.presentation.rest.dto.response.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/admin/users")
@Tag(name = "Administration - Utilisateurs", description = "Gestion des utilisateurs")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class UserAdminController {

    private final UserManagementUseCase userManagementUseCase;
    private final PasswordResetUseCase passwordResetUseCase;
    private final UserRoleRepositoryPort userRoleRepository;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Créer un utilisateur")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody CreateUserRequest request,
                                                                 @AuthenticationPrincipal User currentUser) {
        User user = userManagementUseCase.createUser(new UserManagementUseCase.CreateUserCommand(
                request.email(), request.firstName(), request.lastName(), request.phoneNumber(),
                request.filialeId(), request.roleId(), request.roleFiliale(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Utilisateur créé", toResponse(user)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Lister les utilisateurs")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> listUsers(
            @RequestParam(required = false) UUID filialeId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UserManagementUseCase.UserPage userPage = userManagementUseCase.listUsers(filialeId, search, page, size);
        List<UserResponse> responses = userPage.content().stream()
                .map(this::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.of(responses, page, size,
                userPage.totalElements(), userPage.totalPages())));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Obtenir un utilisateur par ID")
    public ResponseEntity<ApiResponse<UserResponse>> getUser(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(toResponse(userManagementUseCase.getById(id))));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier un utilisateur")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(@PathVariable UUID id,
                                                                 @Valid @RequestBody UpdateUserRequest request,
                                                                 @AuthenticationPrincipal User currentUser) {
        User updated = userManagementUseCase.updateUser(new UserManagementUseCase.UpdateUserCommand(
                id, request.firstName(), request.lastName(), request.phoneNumber(),
                request.preferredLocale(), currentUser.getId()));
        return ResponseEntity.ok(ApiResponse.ok("Utilisateur mis à jour", toResponse(updated)));
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Activer un utilisateur")
    public ResponseEntity<ApiResponse<Void>> activateUser(@PathVariable UUID id,
                                                           @AuthenticationPrincipal User currentUser) {
        userManagementUseCase.activateUser(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Utilisateur activé"));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Désactiver un utilisateur")
    public ResponseEntity<ApiResponse<Void>> deactivateUser(@PathVariable UUID id,
                                                             @AuthenticationPrincipal User currentUser) {
        userManagementUseCase.deactivateUser(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Utilisateur désactivé"));
    }

    @PostMapping("/{id}/unlock")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Déverrouiller un compte")
    public ResponseEntity<ApiResponse<Void>> unlockUser(@PathVariable UUID id,
                                                         @AuthenticationPrincipal User currentUser) {
        userManagementUseCase.unlockUser(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Compte déverrouillé"));
    }

    @PostMapping("/{id}/reset-password")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Forcer la réinitialisation du mot de passe")
    public ResponseEntity<ApiResponse<Void>> adminResetPassword(@PathVariable UUID id,
                                                                  @AuthenticationPrincipal User currentUser) {
        passwordResetUseCase.adminResetPassword(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Mot de passe réinitialisé, email envoyé à l'utilisateur"));
    }

    private UserResponse toResponse(User user) {
        List<com.menko.rh.domain.model.UserRole> roles = userRoleRepository.findByUserId(user.getId());
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .preferredLocale(user.getPreferredLocale())
                .filialeId(user.getFilialeId())
                .active(user.isActive())
                .emailVerified(user.isEmailVerified())
                .locked(user.isLocked())
                .lockedUntil(user.getLockedUntil())
                .lastLoginAt(user.getLastLoginAt())
                .mustChangePassword(user.isMustChangePassword())
                .createdAt(user.getCreatedAt())
                .roles(roles.stream().map(ur -> ur.getRole().getNom()).distinct().collect(Collectors.toList()))
                .permissions(roles.stream().flatMap(ur -> ur.getRole().getPermissions().stream())
                        .map(p -> p.getCode()).distinct().collect(Collectors.toList()))
                .build();
    }
}
