package com.menko.rh;

import com.menko.rh.application.usecase.InternshipUseCaseImpl;
import com.menko.rh.domain.exception.InternshipNotFoundException;
import com.menko.rh.domain.exception.InvalidInternshipStatusException;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.InternshipUseCase;
import com.menko.rh.domain.port.out.InternshipRepository;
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
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires — InternshipUseCaseImpl")
class InternshipUseCaseImplTest {

    @Mock private InternshipRepository repository;

    private InternshipUseCaseImpl useCase;

    private final UUID internshipId = UUID.randomUUID();
    private final UUID filialeId = UUID.randomUUID();
    private final UUID departmentId = UUID.randomUUID();
    private final UUID tutorId = UUID.randomUUID();
    private final UUID createdBy = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new InternshipUseCaseImpl(repository);
    }

    @Test
    @DisplayName("createInternship — crée en statut PENDING")
    void createInternship_createsWithStatusPending() {
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        InternshipAgreement result = useCase.createInternship(buildCreateCommand());

        assertThat(result.getStatus()).isEqualTo(InternshipStatus.PENDING);
        assertThat(result.getStudentFirstName()).isEqualTo("Alice");
        assertThat(result.getStudentLastName()).isEqualTo("Dupont");
        assertThat(result.getFilialeId()).isEqualTo(filialeId);
    }

    @Test
    @DisplayName("activate — passe le statut PENDING → ACTIVE")
    void activate_changesPendingToActive() {
        InternshipAgreement pending = buildInternship(InternshipStatus.PENDING);
        when(repository.findByIdAndFilialeId(internshipId, filialeId)).thenReturn(Optional.of(pending));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        InternshipAgreement result = useCase.activate(internshipId, filialeId);

        assertThat(result.getStatus()).isEqualTo(InternshipStatus.ACTIVE);
    }

    @Test
    @DisplayName("activate — lève InvalidInternshipStatusException si pas en PENDING")
    void activate_throwsWhenNotPending() {
        InternshipAgreement active = buildInternship(InternshipStatus.ACTIVE);
        when(repository.findByIdAndFilialeId(internshipId, filialeId)).thenReturn(Optional.of(active));

        assertThatThrownBy(() -> useCase.activate(internshipId, filialeId))
                .isInstanceOf(InvalidInternshipStatusException.class);
    }

    @Test
    @DisplayName("complete — passe le statut ACTIVE → COMPLETED")
    void complete_changesActiveToCompleted() {
        InternshipAgreement active = buildInternship(InternshipStatus.ACTIVE);
        when(repository.findByIdAndFilialeId(internshipId, filialeId)).thenReturn(Optional.of(active));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        InternshipAgreement result = useCase.complete(internshipId, filialeId);

        assertThat(result.getStatus()).isEqualTo(InternshipStatus.COMPLETED);
    }

    @Test
    @DisplayName("complete — lève InvalidInternshipStatusException si pas en ACTIVE")
    void complete_throwsWhenNotActive() {
        InternshipAgreement pending = buildInternship(InternshipStatus.PENDING);
        when(repository.findByIdAndFilialeId(internshipId, filialeId)).thenReturn(Optional.of(pending));

        assertThatThrownBy(() -> useCase.complete(internshipId, filialeId))
                .isInstanceOf(InvalidInternshipStatusException.class);
    }

    @Test
    @DisplayName("cancel — annule depuis PENDING ou ACTIVE")
    void cancel_cancelsFromPending() {
        InternshipAgreement pending = buildInternship(InternshipStatus.PENDING);
        when(repository.findByIdAndFilialeId(internshipId, filialeId)).thenReturn(Optional.of(pending));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        InternshipAgreement result = useCase.cancel(internshipId, filialeId);

        assertThat(result.getStatus()).isEqualTo(InternshipStatus.CANCELLED);
    }

    @Test
    @DisplayName("getById — retourne le stage si trouvé")
    void getById_returnsWhenFound() {
        InternshipAgreement internship = buildInternship(InternshipStatus.ACTIVE);
        when(repository.findByIdAndFilialeId(internshipId, filialeId)).thenReturn(Optional.of(internship));

        InternshipAgreement result = useCase.getById(internshipId, filialeId);

        assertThat(result.getId()).isEqualTo(internshipId);
    }

    @Test
    @DisplayName("getById — lève InternshipNotFoundException si introuvable")
    void getById_throwsWhenNotFound() {
        when(repository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getById(internshipId, filialeId))
                .isInstanceOf(InternshipNotFoundException.class);
    }

    @Test
    @DisplayName("listByFiliale — délègue au repository")
    void listByFiliale_delegatesToRepository() {
        when(repository.findByFilialeId(eq(filialeId), isNull(), isNull(), isNull(), anyInt(), anyInt()))
                .thenReturn(new PagedResult<>(List.of(), 0, 0, 0, 20));

        var filter = new InternshipUseCase.InternshipFilter(null, null, null);
        PagedResult<InternshipAgreement> result = useCase.listByFiliale(filialeId, filter, 0, 20);

        assertThat(result.content()).isEmpty();
    }

    // ---- Helpers ----

    private InternshipUseCase.CreateInternshipCommand buildCreateCommand() {
        return new InternshipUseCase.CreateInternshipCommand(
                filialeId, departmentId, "Alice", "Dupont",
                "alice.dupont@univ.cm", "+237650000001",
                "Université de Yaoundé I", "Dr. Martin",
                tutorId, "Stage en développement logiciel",
                LocalDate.now(), LocalDate.now().plusMonths(6), createdBy);
    }

    private InternshipAgreement buildInternship(InternshipStatus status) {
        return InternshipAgreement.builder()
                .id(internshipId)
                .filialeId(filialeId)
                .departmentId(departmentId)
                .studentFirstName("Alice")
                .studentLastName("Dupont")
                .studentEmail("alice.dupont@univ.cm")
                .school("Université de Yaoundé I")
                .companyTutorId(tutorId)
                .subject("Stage développement")
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusMonths(6))
                .status(status)
                .createdBy(createdBy)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
