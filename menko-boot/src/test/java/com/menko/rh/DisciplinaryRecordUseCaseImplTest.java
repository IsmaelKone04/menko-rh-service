package com.menko.rh;

import com.menko.rh.application.usecase.DisciplinaryRecordUseCaseImpl;
import com.menko.rh.domain.exception.DisciplinaryRecordNotFoundException;
import com.menko.rh.domain.exception.DisciplinaryTypeNotFoundException;
import com.menko.rh.domain.exception.InvalidDisciplinaryStatusException;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.DisciplinaryRecordUseCase;
import com.menko.rh.domain.port.out.*;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires — DisciplinaryRecordUseCaseImpl")
class DisciplinaryRecordUseCaseImplTest {

    @Mock private DisciplinaryRecordRepositoryPort recordRepository;
    @Mock private DisciplinaryTypeRepositoryPort typeRepository;
    @Mock private DisciplinaryAttachmentRepositoryPort attachmentRepository;

    private DisciplinaryRecordUseCaseImpl useCase;

    private final UUID recordId = UUID.randomUUID();
    private final UUID filialeId = UUID.randomUUID();
    private final UUID employeeId = UUID.randomUUID();
    private final UUID typeId = UUID.randomUUID();
    private final UUID actorId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new DisciplinaryRecordUseCaseImpl(recordRepository, typeRepository, attachmentRepository);
    }

    @Test
    @DisplayName("createRecord — lève DisciplinaryTypeNotFoundException si type introuvable")
    void createRecord_throwsWhenTypeNotFound() {
        when(typeRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.createRecord(buildCreateCommand()))
                .isInstanceOf(DisciplinaryTypeNotFoundException.class);
    }

    @Test
    @DisplayName("createRecord — crée en statut DRAFT si type existe")
    void createRecord_createsWithStatusDraft() {
        when(typeRepository.findById(typeId)).thenReturn(Optional.of(buildDisciplinaryType()));
        when(recordRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        DisciplinaryRecord result = useCase.createRecord(buildCreateCommand());

        assertThat(result.getStatus()).isEqualTo(DisciplinaryRecordStatus.DRAFT);
        assertThat(result.getEmployeeId()).isEqualTo(employeeId);
        assertThat(result.getFilialeId()).isEqualTo(filialeId);
        verify(recordRepository).save(any());
    }

    @Test
    @DisplayName("getById — lève DisciplinaryRecordNotFoundException si introuvable")
    void getById_throwsWhenNotFound() {
        when(recordRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getById(recordId, filialeId))
                .isInstanceOf(DisciplinaryRecordNotFoundException.class);
    }

    @Test
    @DisplayName("getById — retourne le dossier si trouvé")
    void getById_returnsRecordWhenFound() {
        DisciplinaryRecord record = buildRecord(DisciplinaryRecordStatus.DRAFT);
        when(recordRepository.findByIdAndFilialeId(recordId, filialeId)).thenReturn(Optional.of(record));

        DisciplinaryRecord result = useCase.getById(recordId, filialeId);

        assertThat(result.getId()).isEqualTo(recordId);
    }

    @Test
    @DisplayName("notify — change le statut DRAFT → NOTIFIED")
    void notify_changesDraftToNotified() {
        DisciplinaryRecord draft = buildRecord(DisciplinaryRecordStatus.DRAFT);
        when(recordRepository.findByIdAndFilialeId(recordId, filialeId)).thenReturn(Optional.of(draft));
        when(recordRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        DisciplinaryRecord result = useCase.notify(recordId, filialeId, LocalDate.now());

        assertThat(result.getStatus()).isEqualTo(DisciplinaryRecordStatus.NOTIFIED);
    }

    @Test
    @DisplayName("notify — lève InvalidDisciplinaryStatusException si pas en DRAFT")
    void notify_throwsWhenNotDraft() {
        DisciplinaryRecord notified = buildRecord(DisciplinaryRecordStatus.NOTIFIED);
        when(recordRepository.findByIdAndFilialeId(recordId, filialeId)).thenReturn(Optional.of(notified));

        assertThatThrownBy(() -> useCase.notify(recordId, filialeId, LocalDate.now()))
                .isInstanceOf(InvalidDisciplinaryStatusException.class);
    }

    @Test
    @DisplayName("close — change le statut NOTIFIED → CLOSED")
    void close_changesNotifiedToClosed() {
        DisciplinaryRecord notified = buildRecord(DisciplinaryRecordStatus.NOTIFIED);
        when(recordRepository.findByIdAndFilialeId(recordId, filialeId)).thenReturn(Optional.of(notified));
        when(recordRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        DisciplinaryRecord result = useCase.close(recordId, filialeId);

        assertThat(result.getStatus()).isEqualTo(DisciplinaryRecordStatus.CLOSED);
    }

    @Test
    @DisplayName("listByFiliale — délègue au repository")
    void listByFiliale_delegatesToRepository() {
        when(recordRepository.findByFiliale(any(), any(), any(), any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(new PagedResult<>(List.of(), 0, 0, 0, 20));

        var filter = new DisciplinaryRecordUseCase.RecordFilter(null, null, null, null, null);
        PagedResult<DisciplinaryRecord> result = useCase.listByFiliale(filialeId, filter, 0, 20);

        assertThat(result.content()).isEmpty();
    }

    // ---- Helpers ----

    private DisciplinaryRecordUseCase.CreateRecordCommand buildCreateCommand() {
        return new DisciplinaryRecordUseCase.CreateRecordCommand(
                employeeId, filialeId, typeId,
                "Faute professionnelle grave", LocalDate.now(), actorId);
    }

    private DisciplinaryType buildDisciplinaryType() {
        return DisciplinaryType.builder()
                .id(typeId)
                .code(DisciplinarySanctionCode.WARNING)
                .name("Avertissement")
                .legalDelayDays(5)
                .active(true)
                .build();
    }

    private DisciplinaryRecord buildRecord(DisciplinaryRecordStatus status) {
        return DisciplinaryRecord.builder()
                .id(recordId)
                .employeeId(employeeId)
                .filialeId(filialeId)
                .typeId(typeId)
                .description("Faute grave")
                .incidentDate(LocalDate.now())
                .status(status)
                .createdBy(actorId)
                .attachments(List.of())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
