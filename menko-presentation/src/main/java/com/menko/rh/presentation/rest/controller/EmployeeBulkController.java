package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.EmployeeBulkUseCase;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.BulkImportResultResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/filiales/{filialeId}/employees")
@Tag(name = "Employés", description = "Import/export CSV en masse des employés")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class EmployeeBulkController {

    private final EmployeeBulkUseCase employeeBulkUseCase;
    private final FilialeAccessGuard  filialeAccessGuard;

    @GetMapping("/export")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Exporter tous les employés de la filiale en CSV")
    public ResponseEntity<byte[]> exportCsv(
            @PathVariable UUID filialeId,
            @AuthenticationPrincipal User currentUser) {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        byte[] csv = employeeBulkUseCase.exportCsv(filialeId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv;charset=UTF-8"));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("employees-" + filialeId + ".csv").build());
        return ResponseEntity.ok().headers(headers).body(csv);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Importer des employés depuis un fichier CSV (créer ou mettre à jour par matricule)")
    public ResponseEntity<ApiResponse<BulkImportResultResponse>> importCsv(
            @PathVariable UUID filialeId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal User currentUser) throws IOException {
        filialeAccessGuard.assertAccess(filialeId, currentUser);
        EmployeeBulkUseCase.BulkImportResult result =
                employeeBulkUseCase.importCsv(filialeId, file.getBytes(), currentUser.getId());
        BulkImportResultResponse response = BulkImportResultResponse.builder()
                .created(result.created())
                .updated(result.updated())
                .skipped(result.skipped())
                .errors(result.errors())
                .build();
        String message = "Import terminé : %d créés, %d mis à jour, %d ignorés"
                .formatted(result.created(), result.updated(), result.skipped());
        return ResponseEntity.ok(ApiResponse.ok(message, response));
    }
}
