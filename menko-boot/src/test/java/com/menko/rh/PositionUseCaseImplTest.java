package com.menko.rh;

import com.menko.rh.application.usecase.PositionUseCaseImpl;
import com.menko.rh.domain.exception.PositionNotFoundException;
import com.menko.rh.domain.model.Position;
import com.menko.rh.domain.port.in.PositionUseCase;
import com.menko.rh.domain.port.out.PositionRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires — PositionUseCaseImpl")
class PositionUseCaseImplTest {

    @Mock
    private PositionRepositoryPort positionRepository;

    private PositionUseCaseImpl useCase;

    private final UUID filialeId = UUID.randomUUID();
    private final UUID departmentId = UUID.randomUUID();
    private final UUID positionId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new PositionUseCaseImpl(positionRepository);
    }

    @Test
    @DisplayName("createPosition — code est mis en majuscules, active=true")
    void createPosition_uppercasesCodeAndSetsActive() {
        var command = new PositionUseCase.CreatePositionCommand(
                filialeId, departmentId, "Développeur Senior", "dev-sr",
                "Description", "Responsabilités", "Qualifications",
                3, BigDecimal.valueOf(500_000), BigDecimal.valueOf(800_000), userId);
        when(positionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Position result = useCase.createPosition(command);

        assertThat(result.getCode()).isEqualTo("DEV-SR");
        assertThat(result.isActive()).isTrue();
        assertThat(result.getLevel()).isEqualTo(3);
        assertThat(result.getFilialeId()).isEqualTo(filialeId);
    }

    @Test
    @DisplayName("updatePosition — met à jour les champs modifiables")
    void updatePosition_updatesFields() {
        Position existing = buildPosition(positionId, filialeId, departmentId);
        when(positionRepository.findByIdAndFilialeId(positionId, filialeId)).thenReturn(Optional.of(existing));
        when(positionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new PositionUseCase.UpdatePositionCommand(
                positionId, filialeId, "Nouveau titre", "Nouvelle desc",
                "Nouvelles resp", "Nouvelles qualif",
                5, BigDecimal.valueOf(900_000), BigDecimal.valueOf(1_200_000), userId);

        Position result = useCase.updatePosition(command);

        assertThat(result.getTitle()).isEqualTo("Nouveau titre");
        assertThat(result.getLevel()).isEqualTo(5);
        assertThat(result.getUpdatedBy()).isEqualTo(userId);
    }

    @Test
    @DisplayName("updatePosition — lève PositionNotFoundException si introuvable")
    void updatePosition_throwsWhenNotFound() {
        when(positionRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        var command = new PositionUseCase.UpdatePositionCommand(
                positionId, filialeId, "X", null, null, null, 1, null, null, userId);

        assertThatThrownBy(() -> useCase.updatePosition(command))
                .isInstanceOf(PositionNotFoundException.class);
    }

    @Test
    @DisplayName("getById — retourne le poste si trouvé")
    void getById_returnsWhenFound() {
        Position pos = buildPosition(positionId, filialeId, departmentId);
        when(positionRepository.findByIdAndFilialeId(positionId, filialeId)).thenReturn(Optional.of(pos));

        Position result = useCase.getById(positionId, filialeId);

        assertThat(result.getId()).isEqualTo(positionId);
    }

    @Test
    @DisplayName("getById — lève PositionNotFoundException si introuvable")
    void getById_throwsWhenNotFound() {
        when(positionRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getById(positionId, filialeId))
                .isInstanceOf(PositionNotFoundException.class);
    }

    @Test
    @DisplayName("listByFiliale — activeOnly=true appelle findByFilialeIdAndActive")
    void listByFiliale_activeOnly_callsCorrectRepo() {
        when(positionRepository.findByFilialeIdAndActive(filialeId, true)).thenReturn(List.of());

        useCase.listByFiliale(filialeId, true);

        verify(positionRepository).findByFilialeIdAndActive(filialeId, true);
        verify(positionRepository, never()).findByFilialeId(any());
    }

    @Test
    @DisplayName("listByDepartment — activeOnly=true filtre par département et actif")
    void listByDepartment_activeOnly_callsCorrectRepo() {
        when(positionRepository.findByDepartmentIdAndActive(departmentId, filialeId, true)).thenReturn(List.of());

        useCase.listByDepartment(departmentId, filialeId, true);

        verify(positionRepository).findByDepartmentIdAndActive(departmentId, filialeId, true);
    }

    @Test
    @DisplayName("activate — passe active à true")
    void activate_setsActiveTrue() {
        Position pos = buildPosition(positionId, filialeId, departmentId);
        when(positionRepository.findByIdAndFilialeId(positionId, filialeId)).thenReturn(Optional.of(pos));

        useCase.activate(positionId, filialeId, userId);

        ArgumentCaptor<Position> captor = ArgumentCaptor.forClass(Position.class);
        verify(positionRepository).save(captor.capture());
        assertThat(captor.getValue().isActive()).isTrue();
    }

    @Test
    @DisplayName("deactivate — passe active à false")
    void deactivate_setsActiveFalse() {
        Position pos = buildPosition(positionId, filialeId, departmentId);
        when(positionRepository.findByIdAndFilialeId(positionId, filialeId)).thenReturn(Optional.of(pos));

        useCase.deactivate(positionId, filialeId, userId);

        ArgumentCaptor<Position> captor = ArgumentCaptor.forClass(Position.class);
        verify(positionRepository).save(captor.capture());
        assertThat(captor.getValue().isActive()).isFalse();
    }

    @Test
    @DisplayName("activate — lève PositionNotFoundException si introuvable")
    void activate_throwsWhenNotFound() {
        when(positionRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.activate(positionId, filialeId, userId))
                .isInstanceOf(PositionNotFoundException.class);
    }

    private Position buildPosition(UUID id, UUID filiale, UUID dept) {
        return Position.builder()
                .id(id)
                .filialeId(filiale)
                .departmentId(dept)
                .title("Développeur")
                .code("DEV")
                .level(2)
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(userId)
                .updatedBy(userId)
                .build();
    }
}
