package com.menko.rh.presentation.rest.controller;

import com.menko.rh.domain.model.DocumentCategory;
import com.menko.rh.domain.model.EmployeeDocument;
import com.menko.rh.domain.model.User;
import com.menko.rh.domain.port.in.DocumentUseCase;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.DocumentCategoryResponse;
import com.menko.rh.presentation.rest.dto.response.DocumentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Documents RH", description = "Gestion des documents RH des employés")
public class DocumentController {

    private final DocumentUseCase documentUseCase;
    private final FilialeAccessGuard filialeAccessGuard;

    @PostMapping("/api/v1/filiales/{filialeId}/employees/{employeeId}/documents")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Uploader un document pour un employé",
               description = "Types acceptés : PDF, DOCX, JPEG, PNG. Taille max : 10 Mo. Crée une nouvelle version si un document de même catégorie existe déjà.")
    public ResponseEntity<ApiResponse<DocumentResponse>> upload(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("categoryId") UUID categoryId,
            @RequestParam(value = "description", required = false) String description,
            @AuthenticationPrincipal User currentUser) throws IOException {

        filialeAccessGuard.assertAccess(filialeId, currentUser);

        String fileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : file.getName();
        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";

        EmployeeDocument document = documentUseCase.upload(new DocumentUseCase.UploadDocumentCommand(
                employeeId,
                filialeId,
                categoryId,
                fileName,
                contentType,
                file.getSize(),
                file.getBytes(),
                description,
                currentUser.getId()
        ));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Document uploadé avec succès", toResponse(document)));
    }

    @GetMapping("/api/v1/filiales/{filialeId}/employees/{employeeId}/documents")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'MANAGER')")
    @Operation(summary = "Lister les documents d'un employé")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> list(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @RequestParam(value = "categoryId", required = false) UUID categoryId,
            @RequestParam(value = "activeOnly", defaultValue = "true") boolean activeOnly,
            @AuthenticationPrincipal User currentUser) {

        filialeAccessGuard.assertAccess(filialeId, currentUser);

        List<DocumentResponse> docs = documentUseCase.listByEmployee(
                new DocumentUseCase.DocumentFilter(employeeId, filialeId, categoryId, activeOnly))
                .stream().map(this::toResponse).toList();

        return ResponseEntity.ok(ApiResponse.ok(docs));
    }

    @GetMapping("/api/v1/filiales/{filialeId}/employees/{employeeId}/documents/{documentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE', 'MANAGER')")
    @Operation(summary = "Détail d'un document")
    public ResponseEntity<ApiResponse<DocumentResponse>> getById(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @PathVariable UUID documentId,
            @AuthenticationPrincipal User currentUser) {

        filialeAccessGuard.assertAccess(filialeId, currentUser);

        EmployeeDocument document = documentUseCase.getById(documentId, employeeId, filialeId);
        return ResponseEntity.ok(ApiResponse.ok(toResponse(document)));
    }

    @GetMapping("/api/v1/filiales/{filialeId}/employees/{employeeId}/documents/{documentId}/download")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH', 'RESPONSABLE_FILIALE')")
    @Operation(summary = "Télécharger le fichier d'un document")
    @SuppressWarnings("null")
    public ResponseEntity<byte[]> download(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @PathVariable UUID documentId,
            @AuthenticationPrincipal User currentUser) {

        filialeAccessGuard.assertAccess(filialeId, currentUser);

        EmployeeDocument document = documentUseCase.getById(documentId, employeeId, filialeId);
        byte[] content = documentUseCase.download(documentId, employeeId, filialeId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(document.getContentType()));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(document.getFileName())
                .build());
        headers.setContentLength(content.length);

        return new ResponseEntity<>(content, headers, HttpStatus.OK);
    }

    @DeleteMapping("/api/v1/filiales/{filialeId}/employees/{employeeId}/documents/{documentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Archiver un document (soft delete)")
    public ResponseEntity<ApiResponse<Void>> archive(
            @PathVariable UUID filialeId,
            @PathVariable UUID employeeId,
            @PathVariable UUID documentId,
            @AuthenticationPrincipal User currentUser) {

        filialeAccessGuard.assertAccess(filialeId, currentUser);
        documentUseCase.archive(documentId, employeeId, filialeId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.ok("Document archivé"));
    }

    @GetMapping("/api/v1/documents/categories")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Lister les catégories de documents disponibles")
    public ResponseEntity<ApiResponse<List<DocumentCategoryResponse>>> listCategories() {
        List<DocumentCategoryResponse> categories = documentUseCase.listCategories()
                .stream().map(this::toCategoryResponse).toList();
        return ResponseEntity.ok(ApiResponse.ok(categories));
    }

    // ---- Mappers ----

    private DocumentResponse toResponse(EmployeeDocument d) {
        return DocumentResponse.builder()
                .id(d.getId())
                .employeeId(d.getEmployeeId())
                .categoryId(d.getCategoryId())
                .fileName(d.getFileName())
                .contentType(d.getContentType())
                .fileSize(d.getFileSize())
                .version(d.getVersion())
                .isActive(d.isActive())
                .description(d.getDescription())
                .uploadedBy(d.getUploadedBy())
                .uploadedAt(d.getUploadedAt())
                .createdAt(d.getCreatedAt())
                .build();
    }

    private DocumentCategoryResponse toCategoryResponse(DocumentCategory c) {
        return DocumentCategoryResponse.builder()
                .id(c.getId())
                .code(c.getCode())
                .label(c.getLabel())
                .description(c.getDescription())
                .requiresSensitiveRole(c.isRequiresSensitiveRole())
                .build();
    }
}
