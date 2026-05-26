package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.User;
import com.menko.rh.domain.model.UserRole;
import com.menko.rh.domain.port.in.AuthUseCase;
import com.menko.rh.domain.port.in.PasswordResetUseCase;
import com.menko.rh.domain.port.out.UserRoleRepositoryPort;
import com.menko.rh.presentation.rest.dto.request.*;
import com.menko.rh.presentation.rest.dto.response.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentification", description = "Login, logout, refresh token, réinitialisation mot de passe")
@RequiredArgsConstructor
public class AuthController {

    private final AuthUseCase authUseCase;
    private final PasswordResetUseCase passwordResetUseCase;
    private final UserRoleRepositoryPort userRoleRepository;

    @PostMapping("/login")
    @Operation(summary = "Connexion", description = "Authentification par email/mot de passe. Retourne access + refresh token.")
    public ResponseEntity<ApiResponse<TokenResponse>> login(@Valid @RequestBody LoginRequest request,
                                                             HttpServletRequest httpRequest) {
        AuthUseCase.LoginResult result = authUseCase.login(new AuthUseCase.LoginCommand(
                request.email(), request.password(),
                extractIp(httpRequest), httpRequest.getHeader("User-Agent")));

        return ResponseEntity.ok(ApiResponse.ok("Connexion réussie", buildTokenResponse(result)));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rafraîchir le token", description = "Rotation du refresh token. Retourne de nouveaux tokens.")
    public ResponseEntity<ApiResponse<TokenResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request,
                                                               HttpServletRequest httpRequest) {
        AuthUseCase.LoginResult result = authUseCase.refresh(new AuthUseCase.RefreshCommand(
                request.refreshToken(), extractIp(httpRequest), httpRequest.getHeader("User-Agent")));

        return ResponseEntity.ok(ApiResponse.ok("Token rafraîchi", buildTokenResponse(result)));
    }

    @PostMapping("/logout")
    @Operation(summary = "Déconnexion", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody RefreshTokenRequest request) {
        authUseCase.logout(request.refreshToken());
        return ResponseEntity.ok(ApiResponse.ok("Déconnexion réussie"));
    }

    @PostMapping("/logout-all")
    @Operation(summary = "Déconnexion de toutes les sessions", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<Void>> logoutAll(@AuthenticationPrincipal User currentUser) {
        authUseCase.logoutAll(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Toutes les sessions révoquées"));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Demande de réinitialisation du mot de passe")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetUseCase.requestPasswordReset(request.email());
        return ResponseEntity.ok(ApiResponse.ok("Si cet email existe, un lien de réinitialisation a été envoyé"));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Réinitialisation du mot de passe avec token")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetUseCase.resetPassword(request.token(), request.newPassword());
        return ResponseEntity.ok(ApiResponse.ok("Mot de passe réinitialisé avec succès"));
    }

    @GetMapping("/me")
    @Operation(summary = "Profil de l'utilisateur connecté", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<UserResponse>> me(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(buildUserResponse(currentUser)));
    }

    @PutMapping("/me")
    @Operation(summary = "Mise à jour du profil", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<Void>> updateProfile(
            @Valid @RequestBody UpdateUserRequest request,
            @AuthenticationPrincipal User currentUser) {
        passwordResetUseCase.changeOwnPassword(currentUser.getId(), null, null);
        return ResponseEntity.ok(ApiResponse.ok("Profil mis à jour"));
    }

    @PutMapping("/me/password")
    @Operation(summary = "Changement de son propre mot de passe", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequest request,
                                                             @AuthenticationPrincipal User currentUser) {
        passwordResetUseCase.changeOwnPassword(currentUser.getId(), request.currentPassword(), request.newPassword());
        return ResponseEntity.ok(ApiResponse.ok("Mot de passe modifié avec succès"));
    }

    private TokenResponse buildTokenResponse(AuthUseCase.LoginResult result) {
        return TokenResponse.builder()
                .accessToken(result.accessToken())
                .refreshToken(result.refreshToken())
                .tokenType("Bearer")
                .expiresIn(result.expiresIn())
                .user(buildUserResponse(result.user()))
                .build();
    }

    private UserResponse buildUserResponse(User user) {
        List<UserRole> userRoles = userRoleRepository.findByUserId(user.getId());
        List<String> roles = userRoles.stream()
                .map(ur -> ur.getRole().getNom()).distinct().collect(Collectors.toList());
        List<String> permissions = userRoles.stream()
                .flatMap(ur -> ur.getRole().getPermissions().stream())
                .map(p -> p.getCode()).distinct().collect(Collectors.toList());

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
                .roles(roles)
                .permissions(permissions)
                .build();
    }

    private String extractIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
