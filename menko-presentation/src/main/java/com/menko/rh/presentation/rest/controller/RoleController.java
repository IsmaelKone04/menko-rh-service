package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.port.out.UserRoleRepositoryPort;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.PermissionResponse;
import com.menko.rh.presentation.rest.dto.response.RoleResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Administration - Rôles & Permissions", description = "Consultation des rôles et permissions")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
public class RoleController {

    private final UserRoleRepositoryPort userRoleRepository;

    @GetMapping("/roles")
    @Operation(summary = "Lister tous les rôles")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> listRoles() {
        List<RoleResponse> roles = userRoleRepository.findAllRoles().stream()
                .map(r -> RoleResponse.builder()
                        .id(r.getId())
                        .nom(r.getNom())
                        .description(r.getDescription())
                        .permissions(r.getPermissions().stream()
                                .map(p -> PermissionResponse.builder()
                                        .id(p.getId())
                                        .code(p.getCode())
                                        .description(p.getDescription())
                                        .module(p.getModule())
                                        .build())
                                .collect(Collectors.toList()))
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(roles));
    }

    @GetMapping("/permissions")
    @Operation(summary = "Lister toutes les permissions")
    public ResponseEntity<ApiResponse<List<PermissionResponse>>> listPermissions() {
        List<PermissionResponse> permissions = userRoleRepository.findAllPermissions().stream()
                .map(p -> PermissionResponse.builder()
                        .id(p.getId())
                        .code(p.getCode())
                        .description(p.getDescription())
                        .module(p.getModule())
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(permissions));
    }
}
