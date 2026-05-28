package com.menko.rh;

import com.menko.rh.application.usecase.DocumentUseCaseImpl;
import com.menko.rh.domain.exception.*;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.DocumentUseCase;
import com.menko.rh.domain.port.out.DocumentRepositoryPort;
import com.menko.rh.domain.port.out.EmployeeRepositoryPort;
import com.menko.rh.domain.port.out.StoragePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires — DocumentUseCaseImpl")
class DocumentUseCaseImplTest {

    @Mock private DocumentRepositoryPort documentRepository;
    @Mock private EmployeeRepositoryPort employeeRepository;
    @Mock private StoragePort            storagePort;

    private DocumentUseCaseImpl useCase;

    private final UUID filialeId  = UUID.randomUUID();
    private final UUID employeeId = UUID.randomUUID();
    private final UUID categoryId = UUID.randomUUID();
    private final UUID documentId = UUID.randomUUID();
    private final UUID userId     = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new DocumentUseCaseImpl(documentRepository, employeeRepository, storagePort);
    }

    // ---- upload ----

    @Test
    @DisplayName("upload — lève EmployeeNotFoundException si employé introuvable dans la filiale")
    void upload_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.upload(validUploadCommand()))
                .isInstanceOf(EmployeeNotFoundException.class);

        verifyNoInteractions(documentRepository, storagePort);
    }

    @Test
    @DisplayName("upload — lève DocumentCategoryNotFoundException si catégorie introuvable")
    void upload_throwsWhenCategoryNotFound() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(documentRepository.findCategoryById(categoryId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.upload(validUploadCommand()))
                .isInstanceOf(DocumentCategoryNotFoundException.class);
    }

    @Test
    @DisplayName("upload — lève DocumentUploadException si fichier trop volumineux (> 10 Mo)")
    void upload_throwsWhenFileTooLarge() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(documentRepository.findCategoryById(categoryId))
                .thenReturn(Optional.of(buildCategory()));

        long oversized = 11L * 1024 * 1024;
        DocumentUseCase.UploadDocumentCommand cmd = new DocumentUseCase.UploadDocumentCommand(
                employeeId, filialeId, categoryId, "test.pdf",
                "application/pdf", oversized, new byte[0], null, userId);

        assertThatThrownBy(() -> useCase.upload(cmd))
                .isInstanceOf(DocumentUploadException.class)
                .hasMessageContaining("volumineux");
    }

    @Test
    @DisplayName("upload — lève DocumentUploadException si type MIME non autorisé")
    void upload_throwsWhenInvalidContentType() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(documentRepository.findCategoryById(categoryId))
                .thenReturn(Optional.of(buildCategory()));

        DocumentUseCase.UploadDocumentCommand cmd = new DocumentUseCase.UploadDocumentCommand(
                employeeId, filialeId, categoryId, "malware.exe",
                "application/octet-stream", 1024L, new byte[0], null, userId);

        assertThatThrownBy(() -> useCase.upload(cmd))
                .isInstanceOf(DocumentUploadException.class)
                .hasMessageContaining("non autorisé");
    }

    @Test
    @DisplayName("upload — désactive les versions précédentes et incrémente la version")
    void upload_deactivatesPreviousAndIncrementsVersion() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(documentRepository.findCategoryById(categoryId))
                .thenReturn(Optional.of(buildCategory()));
        when(documentRepository.countVersions(employeeId, categoryId)).thenReturn(2);
        when(storagePort.generatePath(any(), any(), anyInt(), any())).thenReturn("some/path/v3/file.pdf");
        when(documentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        useCase.upload(validUploadCommand());

        verify(documentRepository).deactivatePreviousVersions(employeeId, categoryId);
        ArgumentCaptor<EmployeeDocument> captor = ArgumentCaptor.forClass(EmployeeDocument.class);
        verify(documentRepository).save(captor.capture());
        assertThat(captor.getValue().getVersion()).isEqualTo(3);
        assertThat(captor.getValue().isActive()).isTrue();
    }

    @Test
    @DisplayName("upload — appelle storagePort.store avec les bons arguments")
    void upload_storesFileViaStoragePort() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(documentRepository.findCategoryById(categoryId))
                .thenReturn(Optional.of(buildCategory()));
        when(documentRepository.countVersions(employeeId, categoryId)).thenReturn(0);
        when(storagePort.generatePath(any(), any(), eq(1), any())).thenReturn("emp/CONTRACT/v1/doc.pdf");
        when(documentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        byte[] content = "PDF content".getBytes();
        DocumentUseCase.UploadDocumentCommand cmd = new DocumentUseCase.UploadDocumentCommand(
                employeeId, filialeId, categoryId, "doc.pdf",
                "application/pdf", content.length, content, null, userId);

        useCase.upload(cmd);

        verify(storagePort).store("emp/CONTRACT/v1/doc.pdf", content, "application/pdf");
    }

    // ---- getById ----

    @Test
    @DisplayName("getById — lève DocumentNotFoundException si document d'un autre employé")
    void getById_throwsWhenDocumentBelongsToDifferentEmployee() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        UUID otherEmployee = UUID.randomUUID();
        when(documentRepository.findById(documentId))
                .thenReturn(Optional.of(buildDocument(otherEmployee)));

        assertThatThrownBy(() -> useCase.getById(documentId, employeeId, filialeId))
                .isInstanceOf(DocumentNotFoundException.class);
    }

    // ---- archive ----

    @Test
    @DisplayName("archive — passe isActive à false et sauvegarde")
    void archive_setsIsActiveFalse() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(documentRepository.findById(documentId))
                .thenReturn(Optional.of(buildDocument(employeeId)));
        when(documentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        useCase.archive(documentId, employeeId, filialeId, userId);

        ArgumentCaptor<EmployeeDocument> captor = ArgumentCaptor.forClass(EmployeeDocument.class);
        verify(documentRepository).save(captor.capture());
        assertThat(captor.getValue().isActive()).isFalse();
    }

    // ---- listCategories ----

    @Test
    @DisplayName("listCategories — délègue au repository et retourne la liste")
    void listCategories_returnsAllCategories() {
        when(documentRepository.findAllCategories()).thenReturn(List.of(buildCategory()));

        List<DocumentCategory> result = useCase.listCategories();

        assertThat(result).hasSize(1);
        verify(documentRepository).findAllCategories();
    }

    // ---- Builders ----

    private DocumentUseCase.UploadDocumentCommand validUploadCommand() {
        return new DocumentUseCase.UploadDocumentCommand(
                employeeId, filialeId, categoryId, "contract.pdf",
                "application/pdf", 1024L, new byte[]{1, 2, 3}, "Contrat CDI", userId);
    }

    private Employee buildEmployee() {
        return Employee.builder()
                .id(employeeId).filialeId(filialeId).employeeNumber("MKD-2026-0001")
                .firstName("Ismael").lastName("Koné").hireDate(LocalDate.now())
                .contractType(ContractType.CDI).contractStartDate(LocalDate.now())
                .employmentStatus(EmploymentStatus.ACTIVE)
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();
    }

    private DocumentCategory buildCategory() {
        return DocumentCategory.builder()
                .id(categoryId).code("CONTRACT").label("Contrat de travail")
                .requiresSensitiveRole(false).active(true).build();
    }

    private EmployeeDocument buildDocument(UUID owner) {
        return EmployeeDocument.builder()
                .id(documentId).employeeId(owner).categoryId(categoryId)
                .fileName("doc.pdf").filePath("path/doc.pdf").contentType("application/pdf")
                .fileSize(1024L).version(1).isActive(true)
                .uploadedBy(userId).uploadedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();
    }
}
