package com.menko.rh;

import com.menko.rh.application.usecase.CertificationUseCaseImpl;
import com.menko.rh.domain.exception.CertificationNotFoundException;
import com.menko.rh.domain.model.Certification;
import com.menko.rh.domain.port.in.CertificationUseCase;
import com.menko.rh.domain.port.out.CertificationRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires — CertificationUseCaseImpl")
class CertificationUseCaseImplTest {

    @Mock private CertificationRepositoryPort certificationRepository;

    private CertificationUseCaseImpl useCase;

    private final UUID certificationId = UUID.randomUUID();
    private final UUID employeeId = UUID.randomUUID();
    private final UUID filialeId = UUID.randomUUID();
    private final UUID sessionId = UUID.randomUUID();
    private final UUID createdBy = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new CertificationUseCaseImpl(certificationRepository);
    }

    @Test
    @DisplayName("addCertification — sauvegarde et retourne la certification")
    void addCertification_savesCertification() {
        when(certificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Certification result = useCase.addCertification(filialeId, buildAddCommand());

        assertThat(result.getEmployeeId()).isEqualTo(employeeId);
        assertThat(result.getName()).isEqualTo("AWS Solutions Architect");
        assertThat(result.getIssuer()).isEqualTo("Amazon Web Services");
        verify(certificationRepository).save(any());
    }

    @Test
    @DisplayName("addCertification — l'id généré est non null")
    void addCertification_generatesId() {
        when(certificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Certification result = useCase.addCertification(filialeId, buildAddCommand());

        assertThat(result.getId()).isNotNull();
    }

    @Test
    @DisplayName("getById — retourne la certification si trouvée dans la filiale")
    void getById_returnsWhenFound() {
        Certification cert = buildCertification();
        when(certificationRepository.findByIdAndEmployeeFilialeId(certificationId, filialeId))
                .thenReturn(Optional.of(cert));

        Certification result = useCase.getById(certificationId, filialeId);

        assertThat(result.getId()).isEqualTo(certificationId);
        assertThat(result.getName()).isEqualTo("AWS Solutions Architect");
    }

    @Test
    @DisplayName("getById — lève CertificationNotFoundException si introuvable")
    void getById_throwsWhenNotFound() {
        when(certificationRepository.findByIdAndEmployeeFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getById(certificationId, filialeId))
                .isInstanceOf(CertificationNotFoundException.class);
    }

    @Test
    @DisplayName("listByEmployee — délègue au repository avec pagination")
    void listByEmployee_delegatesToRepository() {
        when(certificationRepository.findByEmployee(eq(employeeId), eq(filialeId), eq(0), eq(20)))
                .thenReturn(new PagedResult<>(List.of(buildCertification()), 0, 1, 1, 20));

        PagedResult<Certification> result = useCase.listByEmployee(employeeId, filialeId, 0, 20);

        assertThat(result.content()).hasSize(1);
        verify(certificationRepository).findByEmployee(employeeId, filialeId, 0, 20);
    }

    @Test
    @DisplayName("listExpiringBefore — délègue au repository avec la date limite")
    void listExpiringBefore_delegatesToRepository() {
        LocalDate before = LocalDate.now().plusDays(30);
        when(certificationRepository.findExpiringBefore(eq(filialeId), eq(before)))
                .thenReturn(List.of(buildCertification()));

        List<Certification> result = useCase.listExpiringBefore(filialeId, before);

        assertThat(result).hasSize(1);
        verify(certificationRepository).findExpiringBefore(filialeId, before);
    }

    @Test
    @DisplayName("updateCertification — lève CertificationNotFoundException si introuvable")
    void updateCertification_throwsWhenNotFound() {
        when(certificationRepository.findByIdAndEmployeeFilialeId(any(), any())).thenReturn(Optional.empty());

        var command = new CertificationUseCase.UpdateCertificationCommand(
                "Azure Admin", "Microsoft",
                LocalDate.now().minusMonths(1), LocalDate.now().plusYears(2));

        assertThatThrownBy(() -> useCase.updateCertification(certificationId, filialeId, command))
                .isInstanceOf(CertificationNotFoundException.class);
    }

    @Test
    @DisplayName("updateCertification — met à jour le nom et l'émetteur")
    void updateCertification_updatesFields() {
        Certification existing = buildCertification();
        when(certificationRepository.findByIdAndEmployeeFilialeId(certificationId, filialeId))
                .thenReturn(Optional.of(existing));
        when(certificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new CertificationUseCase.UpdateCertificationCommand(
                "Azure Administrator", "Microsoft",
                LocalDate.now().minusMonths(1), LocalDate.now().plusYears(2));

        Certification result = useCase.updateCertification(certificationId, filialeId, command);

        assertThat(result.getName()).isEqualTo("Azure Administrator");
        assertThat(result.getIssuer()).isEqualTo("Microsoft");
    }

    // ---- Helpers ----

    private CertificationUseCase.AddCertificationCommand buildAddCommand() {
        return new CertificationUseCase.AddCertificationCommand(
                employeeId,
                "AWS Solutions Architect",
                "Amazon Web Services",
                LocalDate.now().minusMonths(3),
                LocalDate.now().plusYears(3),
                sessionId,
                createdBy);
    }

    private Certification buildCertification() {
        return Certification.builder()
                .id(certificationId)
                .employeeId(employeeId)
                .name("AWS Solutions Architect")
                .issuer("Amazon Web Services")
                .obtainedDate(LocalDate.now().minusMonths(3))
                .expiryDate(LocalDate.now().plusYears(3))
                .sessionId(sessionId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
