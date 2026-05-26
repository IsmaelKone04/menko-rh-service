package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.MfaUseCase;
import com.menko.rh.presentation.rest.dto.request.ChangePasswordRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.MfaSetupResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth/mfa")
@Tag(name = "MFA", description = "Authentification à double facteur (infrastructure TOTP)")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class MfaController {

    private final MfaUseCase mfaUseCase;

    @PostMapping("/setup")
    @Operation(summary = "Initialiser la configuration MFA")
    public ResponseEntity<ApiResponse<MfaSetupResponse>> initSetup(@AuthenticationPrincipal User currentUser) {
        MfaUseCase.MfaSetupResult result = mfaUseCase.initSetup(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok(MfaSetupResponse.builder()
                .secret(result.secret())
                .qrCodeUrl(result.qrCodeUrl())
                .backupCodes(result.backupCodes())
                .build()));
    }

    @PostMapping("/verify-setup")
    @Operation(summary = "Confirmer et activer le MFA")
    public ResponseEntity<ApiResponse<Void>> confirmSetup(@RequestParam String code,
                                                           @AuthenticationPrincipal User currentUser) {
        mfaUseCase.confirmSetup(currentUser.getId(), code);
        return ResponseEntity.ok(ApiResponse.ok("MFA activé avec succès"));
    }

    @DeleteMapping("/disable")
    @Operation(summary = "Désactiver le MFA")
    public ResponseEntity<ApiResponse<Void>> disable(@Valid @RequestBody ChangePasswordRequest request,
                                                      @AuthenticationPrincipal User currentUser) {
        mfaUseCase.disable(currentUser.getId(), request.currentPassword());
        return ResponseEntity.ok(ApiResponse.ok("MFA désactivé"));
    }
}
