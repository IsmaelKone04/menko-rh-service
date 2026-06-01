package com.menko.rh;

import com.menko.rh.application.usecase.LeaveTypeUseCaseImpl;
import com.menko.rh.domain.exception.LeaveTypeNotFoundException;
import com.menko.rh.domain.model.LeaveType;
import com.menko.rh.domain.port.in.LeaveTypeUseCase;
import com.menko.rh.domain.port.out.LeaveTypeRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires — LeaveTypeUseCaseImpl")
class LeaveTypeUseCaseImplTest {

    @Mock private LeaveTypeRepositoryPort leaveTypeRepository;

    private LeaveTypeUseCaseImpl useCase;

    private final UUID leaveTypeId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new LeaveTypeUseCaseImpl(leaveTypeRepository);
    }

    // ---- create ----

    @Test
    @DisplayName("create — lève IllegalArgumentException si le code existe déjà")
    void create_throwsWhenCodeExists() {
        when(leaveTypeRepository.existsByCode("ANNUEL")).thenReturn(true);

        assertThatThrownBy(() -> useCase.create(
                new LeaveTypeUseCase.CreateLeaveTypeCommand("ANNUEL", "Congé annuel", true, false, 30, 22)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ANNUEL");

        verify(leaveTypeRepository, never()).save(any());
    }

    @Test
    @DisplayName("create — normalise le code en majuscules avant sauvegarde")
    void create_uppercasesCode() {
        when(leaveTypeRepository.existsByCode("annuel")).thenReturn(false);
        when(leaveTypeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        useCase.create(new LeaveTypeUseCase.CreateLeaveTypeCommand("annuel", "Congé annuel", true, false, 30, 22));

        ArgumentCaptor<LeaveType> captor = ArgumentCaptor.forClass(LeaveType.class);
        verify(leaveTypeRepository).save(captor.capture());
        assertThat(captor.getValue().getCode()).isEqualTo("ANNUEL");
    }

    @Test
    @DisplayName("create — crée le type avec active=true et les champs corrects")
    void create_returnsActiveTypeWithCorrectFields() {
        when(leaveTypeRepository.existsByCode("MALADIE")).thenReturn(false);
        when(leaveTypeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LeaveType result = useCase.create(
                new LeaveTypeUseCase.CreateLeaveTypeCommand("MALADIE", "Congé maladie", true, true, 90, 0));

        assertThat(result.isActive()).isTrue();
        assertThat(result.isPaid()).isTrue();
        assertThat(result.isRequiresMedicalCertificate()).isTrue();
        assertThat(result.getMaxDaysPerYear()).isEqualTo(90);
        assertThat(result.getLabel()).isEqualTo("Congé maladie");
        assertThat(result.getId()).isNotNull();
    }

    @Test
    @DisplayName("create — type avec maxDaysPerYear null (illimité) est accepté")
    void create_acceptsNullMaxDays() {
        when(leaveTypeRepository.existsByCode("PARENTAL")).thenReturn(false);
        when(leaveTypeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LeaveType result = useCase.create(
                new LeaveTypeUseCase.CreateLeaveTypeCommand("PARENTAL", "Congé parental", true, false, null, 0));

        assertThat(result.getMaxDaysPerYear()).isNull();
    }

    // ---- update ----

    @Test
    @DisplayName("update — lève LeaveTypeNotFoundException si type introuvable")
    void update_throwsWhenNotFound() {
        when(leaveTypeRepository.findById(leaveTypeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.update(
                new LeaveTypeUseCase.UpdateLeaveTypeCommand(leaveTypeId, "Nouveau label", false, false, 20, 18, true)))
                .isInstanceOf(LeaveTypeNotFoundException.class);

        verify(leaveTypeRepository, never()).save(any());
    }

    @Test
    @DisplayName("update — met à jour les champs et sauvegarde")
    void update_updatesFieldsAndSaves() {
        when(leaveTypeRepository.findById(leaveTypeId)).thenReturn(Optional.of(buildLeaveType(true)));
        when(leaveTypeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LeaveType result = useCase.update(
                new LeaveTypeUseCase.UpdateLeaveTypeCommand(leaveTypeId, "Modifié", false, true, 15, 10, false));

        assertThat(result.getLabel()).isEqualTo("Modifié");
        assertThat(result.isPaid()).isFalse();
        assertThat(result.isRequiresMedicalCertificate()).isTrue();
        assertThat(result.getMaxDaysPerYear()).isEqualTo(15);
        assertThat(result.isActive()).isFalse();
    }

    // ---- getById ----

    @Test
    @DisplayName("getById — lève LeaveTypeNotFoundException si type introuvable")
    void getById_throwsWhenNotFound() {
        when(leaveTypeRepository.findById(leaveTypeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getById(leaveTypeId))
                .isInstanceOf(LeaveTypeNotFoundException.class);
    }

    @Test
    @DisplayName("getById — retourne le type de congé si trouvé")
    void getById_returnsLeaveType() {
        when(leaveTypeRepository.findById(leaveTypeId)).thenReturn(Optional.of(buildLeaveType(true)));

        LeaveType result = useCase.getById(leaveTypeId);

        assertThat(result.getId()).isEqualTo(leaveTypeId);
        assertThat(result.getCode()).isEqualTo("ANNUEL");
    }

    // ---- getByCode ----

    @Test
    @DisplayName("getByCode — lève LeaveTypeNotFoundException si code introuvable")
    void getByCode_throwsWhenNotFound() {
        when(leaveTypeRepository.findByCode("INCONNU")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getByCode("INCONNU"))
                .isInstanceOf(LeaveTypeNotFoundException.class);
    }

    @Test
    @DisplayName("getByCode — retourne le type de congé correspondant")
    void getByCode_returnsLeaveType() {
        when(leaveTypeRepository.findByCode("ANNUEL")).thenReturn(Optional.of(buildLeaveType(true)));

        LeaveType result = useCase.getByCode("ANNUEL");

        assertThat(result.getCode()).isEqualTo("ANNUEL");
    }

    // ---- listAll ----

    @Test
    @DisplayName("listAll — délègue au port avec le flag activeOnly")
    void listAll_delegatesToPort() {
        when(leaveTypeRepository.findAll(true)).thenReturn(List.of(buildLeaveType(true)));

        List<LeaveType> result = useCase.listAll(true);

        assertThat(result).hasSize(1);
        verify(leaveTypeRepository).findAll(true);
    }

    @Test
    @DisplayName("listAll — retourne tous les types quand activeOnly=false")
    void listAll_returnsAllWhenNotFiltered() {
        when(leaveTypeRepository.findAll(false)).thenReturn(
                List.of(buildLeaveType(true), buildLeaveType(false)));

        List<LeaveType> result = useCase.listAll(false);

        assertThat(result).hasSize(2);
        verify(leaveTypeRepository).findAll(false);
    }

    // ---- Builder ----

    private LeaveType buildLeaveType(boolean active) {
        return LeaveType.builder()
                .id(leaveTypeId).code("ANNUEL").label("Congé annuel")
                .paid(true).requiresMedicalCertificate(false)
                .maxDaysPerYear(30).defaultDays(22).active(active)
                .build();
    }
}
