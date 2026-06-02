package com.menko.rh;

import com.menko.rh.application.usecase.JobPostingUseCaseImpl;
import com.menko.rh.domain.exception.JobPostingNotFoundException;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.JobPostingUseCase;
import com.menko.rh.domain.port.out.JobPostingRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires — JobPostingUseCaseImpl")
class JobPostingUseCaseImplTest {

    @Mock private JobPostingRepository repository;

    private JobPostingUseCaseImpl useCase;

    private final UUID jobPostingId = UUID.randomUUID();
    private final UUID filialeId = UUID.randomUUID();
    private final UUID departmentId = UUID.randomUUID();
    private final UUID positionId = UUID.randomUUID();
    private final UUID createdBy = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new JobPostingUseCaseImpl(repository);
    }

    @Test
    @DisplayName("createJobPosting — crée en statut DRAFT")
    void createJobPosting_createsWithStatusDraft() {
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        JobPosting result = useCase.createJobPosting(buildCreateCommand());

        assertThat(result.getStatus()).isEqualTo(JobPostingStatus.DRAFT);
        assertThat(result.getTitle()).isEqualTo("Développeur Backend Senior");
        assertThat(result.getFilialeId()).isEqualTo(filialeId);
    }

    @Test
    @DisplayName("publish — passe le statut à PUBLISHED")
    void publish_changesStatusToPublished() {
        JobPosting draft = buildPosting(JobPostingStatus.DRAFT);
        when(repository.findByIdAndFilialeId(jobPostingId, filialeId)).thenReturn(Optional.of(draft));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        JobPosting result = useCase.publish(jobPostingId, filialeId);

        assertThat(result.getStatus()).isEqualTo(JobPostingStatus.PUBLISHED);
        assertThat(result.getPublishedAt()).isNotNull();
    }

    @Test
    @DisplayName("close — passe le statut à CLOSED")
    void close_changesStatusToClosed() {
        JobPosting published = buildPosting(JobPostingStatus.PUBLISHED);
        when(repository.findByIdAndFilialeId(jobPostingId, filialeId)).thenReturn(Optional.of(published));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        JobPosting result = useCase.close(jobPostingId, filialeId);

        assertThat(result.getStatus()).isEqualTo(JobPostingStatus.CLOSED);
        assertThat(result.getClosedAt()).isNotNull();
    }

    @Test
    @DisplayName("cancel — passe le statut à CANCELLED")
    void cancel_changesStatusToCancelled() {
        JobPosting draft = buildPosting(JobPostingStatus.DRAFT);
        when(repository.findByIdAndFilialeId(jobPostingId, filialeId)).thenReturn(Optional.of(draft));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        JobPosting result = useCase.cancel(jobPostingId, filialeId);

        assertThat(result.getStatus()).isEqualTo(JobPostingStatus.CANCELLED);
    }

    @Test
    @DisplayName("getById — lève JobPostingNotFoundException si introuvable")
    void getById_throwsWhenNotFound() {
        when(repository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getById(jobPostingId, filialeId))
                .isInstanceOf(JobPostingNotFoundException.class);
    }

    @Test
    @DisplayName("getById — retourne l'offre si trouvée")
    void getById_returnsWhenFound() {
        JobPosting posting = buildPosting(JobPostingStatus.DRAFT);
        when(repository.findByIdAndFilialeId(jobPostingId, filialeId)).thenReturn(Optional.of(posting));

        JobPosting result = useCase.getById(jobPostingId, filialeId);

        assertThat(result.getId()).isEqualTo(jobPostingId);
    }

    @Test
    @DisplayName("updateJobPosting — lève JobPostingNotFoundException si introuvable")
    void updateJobPosting_throwsWhenNotFound() {
        when(repository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        var command = new JobPostingUseCase.UpdateJobPostingCommand("Titre", "Desc", "Req", ContractType.CDI);
        assertThatThrownBy(() -> useCase.updateJobPosting(jobPostingId, filialeId, command))
                .isInstanceOf(JobPostingNotFoundException.class);
    }

    @Test
    @DisplayName("updateJobPosting — met à jour le titre et le type de contrat")
    void updateJobPosting_updatesFields() {
        JobPosting existing = buildPosting(JobPostingStatus.DRAFT);
        when(repository.findByIdAndFilialeId(jobPostingId, filialeId)).thenReturn(Optional.of(existing));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new JobPostingUseCase.UpdateJobPostingCommand("Nouveau titre", "Nouvelle desc", "Req", ContractType.CDD);
        JobPosting result = useCase.updateJobPosting(jobPostingId, filialeId, command);

        assertThat(result.getTitle()).isEqualTo("Nouveau titre");
        assertThat(result.getContractType()).isEqualTo(ContractType.CDD);
    }

    @Test
    @DisplayName("listByFiliale — délègue au repository")
    void listByFiliale_delegatesToRepository() {
        when(repository.findByFilialeId(any(), any(), any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(new PagedResult<>(List.of(), 0, 0, 0, 20));

        var filter = new JobPostingUseCase.JobPostingFilter(null, null, null, null);
        PagedResult<JobPosting> result = useCase.listByFiliale(filialeId, filter, 0, 20);

        assertThat(result.content()).isEmpty();
        verify(repository).findByFilialeId(any(), any(), any(), any(), any(), anyInt(), anyInt());
    }

    // ---- Helpers ----

    private JobPostingUseCase.CreateJobPostingCommand buildCreateCommand() {
        return new JobPostingUseCase.CreateJobPostingCommand(
                filialeId, departmentId, positionId,
                "Développeur Backend Senior", "Description du poste",
                "Java 21, Spring Boot", ContractType.CDI, createdBy);
    }

    private JobPosting buildPosting(JobPostingStatus status) {
        return JobPosting.builder()
                .id(jobPostingId)
                .filialeId(filialeId)
                .departmentId(departmentId)
                .positionId(positionId)
                .title("Développeur Backend Senior")
                .description("Description")
                .requirements("Java 21")
                .contractType(ContractType.CDI)
                .status(status)
                .createdBy(createdBy)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
