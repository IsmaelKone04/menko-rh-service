package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.BankAccount;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.BankAccountUseCase;
import com.menko.rh.presentation.rest.dto.request.CreateBankAccountRequest;
import com.menko.rh.presentation.rest.dto.request.UpdateBankAccountRequest;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.BankAccountResponse;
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
@RequestMapping("/api/v1/filiales/{filialeId}/employees/{employeeId}/bank-accounts")
@Tag(name = "Comptes bancaires", description = "Gestion des comptes bancaires d'un employé")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class BankAccountController {

    private final BankAccountUseCase bankAccountUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Ajouter un compte bancaire")
    public ResponseEntity<ApiResponse<BankAccountResponse>> create(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @Valid @RequestBody CreateBankAccountRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        BankAccount account = bankAccountUseCase.create(new BankAccountUseCase.CreateBankAccountCommand(
                employeeId, filialeId, request.bankName(), request.accountHolderName(),
                request.accountNumber(), request.iban(), request.swiftCode(),
                request.bankBranch(), request.primary(), currentUser.getId()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Compte bancaire ajouté", toResponse(account)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Modifier un compte bancaire")
    public ResponseEntity<ApiResponse<BankAccountResponse>> update(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateBankAccountRequest request,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        BankAccount account = bankAccountUseCase.update(new BankAccountUseCase.UpdateBankAccountCommand(
                id, employeeId, filialeId, request.bankName(), request.accountHolderName(),
                request.accountNumber(), request.iban(), request.swiftCode(),
                request.bankBranch(), currentUser.getId()));
        return ResponseEntity.ok(ApiResponse.ok("Compte bancaire mis à jour", toResponse(account)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Lister les comptes bancaires d'un employé")
    public ResponseEntity<ApiResponse<List<BankAccountResponse>>> list(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        List<BankAccountResponse> accounts = bankAccountUseCase.listByEmployee(employeeId, filialeId)
                .stream().map(this::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(accounts));
    }

    @PutMapping("/{id}/primary")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Définir un compte comme compte principal")
    public ResponseEntity<ApiResponse<Void>> setPrimary(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        bankAccountUseCase.setPrimary(id, employeeId, filialeId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Compte principal défini"));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Désactiver un compte bancaire")
    public ResponseEntity<ApiResponse<Void>> deactivate(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        bankAccountUseCase.deactivate(id, employeeId, filialeId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Compte bancaire désactivé"));
    }

    private BankAccountResponse toResponse(BankAccount b) {
        return BankAccountResponse.builder()
                .id(b.getId())
                .employeeId(b.getEmployeeId())
                .bankName(b.getBankName())
                .accountHolderName(b.getAccountHolderName())
                .accountNumber(mask(b.getAccountNumber()))
                .iban(mask(b.getIban()))
                .swiftCode(b.getSwiftCode())
                .bankBranch(b.getBankBranch())
                .primary(b.isPrimary())
                .active(b.isActive())
                .createdAt(b.getCreatedAt())
                .updatedAt(b.getUpdatedAt())
                .build();
    }

    private String mask(String value) {
        if (value == null || value.length() <= 4) return "****";
        return "****" + value.substring(value.length() - 4);
    }
}
