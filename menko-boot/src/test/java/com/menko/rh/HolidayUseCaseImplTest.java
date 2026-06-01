package com.menko.rh;

import com.menko.rh.application.usecase.HolidayUseCaseImpl;
import com.menko.rh.domain.exception.HolidayNotFoundException;
import com.menko.rh.domain.model.Holiday;
import com.menko.rh.domain.port.in.HolidayUseCase;
import com.menko.rh.domain.port.out.HolidayRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires — HolidayUseCaseImpl")
class HolidayUseCaseImplTest {

    @Mock private HolidayRepositoryPort holidayRepositoryPort;

    private HolidayUseCaseImpl useCase;

    private final UUID filialeId = UUID.randomUUID();
    private final UUID holidayId = UUID.randomUUID();
    private final LocalDate feteNationale = LocalDate.of(2026, 12, 25);

    @BeforeEach
    void setUp() {
        useCase = new HolidayUseCaseImpl(holidayRepositoryPort);
    }

    // ---- create ----

    @Test
    @DisplayName("create — crée un jour férié avec active=true")
    void create_createsActiveHoliday() {
        when(holidayRepositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Holiday result = useCase.create(new HolidayUseCase.CreateHolidayCommand(
                filialeId, feteNationale, "Noël", true));

        assertThat(result.isActive()).isTrue();
        assertThat(result.getDate()).isEqualTo(feteNationale);
        assertThat(result.getLabel()).isEqualTo("Noël");
        assertThat(result.isRecurring()).isTrue();
        assertThat(result.getFilialeId()).isEqualTo(filialeId);
        assertThat(result.getId()).isNotNull();
    }

    @Test
    @DisplayName("create — accepte un filialeId null (jour férié national)")
    void create_acceptsNullFilialeId() {
        when(holidayRepositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Holiday result = useCase.create(
                new HolidayUseCase.CreateHolidayCommand(null, feteNationale, "Fête nationale", true));

        assertThat(result.getFilialeId()).isNull();
        assertThat(result.isActive()).isTrue();
    }

    @Test
    @DisplayName("create — délègue la persistance au port")
    void create_savesViaPort() {
        when(holidayRepositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        useCase.create(new HolidayUseCase.CreateHolidayCommand(filialeId, feteNationale, "Noël", false));

        ArgumentCaptor<Holiday> captor = ArgumentCaptor.forClass(Holiday.class);
        verify(holidayRepositoryPort).save(captor.capture());
        assertThat(captor.getValue().getLabel()).isEqualTo("Noël");
        assertThat(captor.getValue().isRecurring()).isFalse();
    }

    // ---- update ----

    @Test
    @DisplayName("update — lève HolidayNotFoundException si jour férié introuvable")
    void update_throwsWhenNotFound() {
        when(holidayRepositoryPort.findById(holidayId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.update(
                new HolidayUseCase.UpdateHolidayCommand(holidayId, "Modifié", false, false)))
                .isInstanceOf(HolidayNotFoundException.class);

        verify(holidayRepositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("update — met à jour label, recurring et active")
    void update_updatesFields() {
        when(holidayRepositoryPort.findById(holidayId)).thenReturn(Optional.of(buildHoliday(true, true)));
        when(holidayRepositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Holiday result = useCase.update(
                new HolidayUseCase.UpdateHolidayCommand(holidayId, "Nouveau Noël", false, false));

        assertThat(result.getLabel()).isEqualTo("Nouveau Noël");
        assertThat(result.isRecurring()).isFalse();
        assertThat(result.isActive()).isFalse();
    }

    @Test
    @DisplayName("update — ne modifie pas la date ni le filialeId")
    void update_preservesDateAndFilialeId() {
        when(holidayRepositoryPort.findById(holidayId)).thenReturn(Optional.of(buildHoliday(true, true)));
        when(holidayRepositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Holiday result = useCase.update(
                new HolidayUseCase.UpdateHolidayCommand(holidayId, "Modifié", true, true));

        assertThat(result.getDate()).isEqualTo(feteNationale);
        assertThat(result.getFilialeId()).isEqualTo(filialeId);
    }

    // ---- getById ----

    @Test
    @DisplayName("getById — lève HolidayNotFoundException si jour férié introuvable")
    void getById_throwsWhenNotFound() {
        when(holidayRepositoryPort.findById(holidayId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getById(holidayId))
                .isInstanceOf(HolidayNotFoundException.class);
    }

    @Test
    @DisplayName("getById — retourne le jour férié si trouvé")
    void getById_returnsHoliday() {
        when(holidayRepositoryPort.findById(holidayId)).thenReturn(Optional.of(buildHoliday(true, true)));

        Holiday result = useCase.getById(holidayId);

        assertThat(result.getId()).isEqualTo(holidayId);
        assertThat(result.getLabel()).isEqualTo("Noël");
    }

    // ---- listByYear ----

    @Test
    @DisplayName("listByYear — délègue au port avec filialeId et l'année")
    void listByYear_delegatesToPort() {
        when(holidayRepositoryPort.findByYear(filialeId, 2026))
                .thenReturn(List.of(buildHoliday(true, true)));

        List<Holiday> result = useCase.listByYear(filialeId, 2026);

        assertThat(result).hasSize(1);
        verify(holidayRepositoryPort).findByYear(filialeId, 2026);
    }

    @Test
    @DisplayName("listByYear — retourne une liste vide si aucun jour férié")
    void listByYear_returnsEmptyList() {
        when(holidayRepositoryPort.findByYear(filialeId, 2030)).thenReturn(List.of());

        List<Holiday> result = useCase.listByYear(filialeId, 2030);

        assertThat(result).isEmpty();
    }

    // ---- listByRange ----

    @Test
    @DisplayName("listByRange — délègue au port avec la plage de dates")
    void listByRange_delegatesToPort() {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to   = LocalDate.of(2026, 12, 31);
        when(holidayRepositoryPort.findByDateRange(filialeId, from, to))
                .thenReturn(List.of(buildHoliday(true, true)));

        List<Holiday> result = useCase.listByRange(filialeId, from, to);

        assertThat(result).hasSize(1);
        verify(holidayRepositoryPort).findByDateRange(filialeId, from, to);
    }

    // ---- Builder ----

    private Holiday buildHoliday(boolean recurring, boolean active) {
        return Holiday.builder()
                .id(holidayId).filialeId(filialeId)
                .date(feteNationale).label("Noël")
                .recurring(recurring).active(active)
                .build();
    }
}
