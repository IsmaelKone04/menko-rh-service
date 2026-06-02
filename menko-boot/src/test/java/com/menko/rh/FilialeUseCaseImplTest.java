package com.menko.rh;

import com.menko.rh.application.usecase.FilialeUseCaseImpl;
import com.menko.rh.domain.exception.FilialeNotFoundException;
import com.menko.rh.domain.model.Filiale;
import com.menko.rh.domain.port.in.FilialeUseCase;
import com.menko.rh.domain.port.out.FilialeRepositoryPort;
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
@DisplayName("Tests unitaires — FilialeUseCaseImpl")
class FilialeUseCaseImplTest {

    @Mock private FilialeRepositoryPort filialeRepository;

    private FilialeUseCaseImpl useCase;

    private final UUID filialeId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new FilialeUseCaseImpl(filialeRepository);
    }

    @Test
    @DisplayName("createFiliale — crée avec code en majuscules et active = true")
    void createFiliale_uppercasesCodeAndSetsActive() {
        when(filialeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new FilialeUseCase.CreateFilialeCommand("menko-sarl", "Menko SARL", "Filiale SARL");
        Filiale result = useCase.createFiliale(command);

        assertThat(result.getCode()).isEqualTo("MENKO-SARL");
        assertThat(result.getNom()).isEqualTo("Menko SARL");
        assertThat(result.isActive()).isTrue();
    }

    @Test
    @DisplayName("getById — retourne la filiale si trouvée")
    void getById_returnsWhenFound() {
        Filiale filiale = buildFiliale(true);
        when(filialeRepository.findById(filialeId)).thenReturn(Optional.of(filiale));

        Filiale result = useCase.getById(filialeId);

        assertThat(result.getId()).isEqualTo(filialeId);
        assertThat(result.getNom()).isEqualTo("Menko Digitech");
    }

    @Test
    @DisplayName("getById — lève FilialeNotFoundException si introuvable")
    void getById_throwsWhenNotFound() {
        when(filialeRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getById(filialeId))
                .isInstanceOf(FilialeNotFoundException.class);
    }

    @Test
    @DisplayName("listAll — retourne toutes les filiales")
    void listAll_returnsAll() {
        List<Filiale> filiales = List.of(buildFiliale(true), buildFiliale(false));
        when(filialeRepository.findAll()).thenReturn(filiales);

        List<Filiale> result = useCase.listAll();

        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("updateFiliale — lève FilialeNotFoundException si introuvable")
    void updateFiliale_throwsWhenNotFound() {
        when(filialeRepository.findById(any())).thenReturn(Optional.empty());

        var command = new FilialeUseCase.UpdateFilialeCommand(filialeId, "Nouveau nom", "Description");
        assertThatThrownBy(() -> useCase.updateFiliale(command))
                .isInstanceOf(FilialeNotFoundException.class);
    }

    @Test
    @DisplayName("updateFiliale — met à jour le nom et la description")
    void updateFiliale_updatesFields() {
        Filiale filiale = buildFiliale(true);
        when(filialeRepository.findById(filialeId)).thenReturn(Optional.of(filiale));
        when(filialeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new FilialeUseCase.UpdateFilialeCommand(filialeId, "Menko Digital", "Nouvelle desc");
        Filiale result = useCase.updateFiliale(command);

        assertThat(result.getNom()).isEqualTo("Menko Digital");
        verify(filialeRepository).save(any());
    }

    @Test
    @DisplayName("deactivate — lève FilialeNotFoundException si introuvable")
    void deactivate_throwsWhenNotFound() {
        when(filialeRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.deactivate(filialeId))
                .isInstanceOf(FilialeNotFoundException.class);
    }

    @Test
    @DisplayName("deactivate — désactive la filiale")
    void deactivate_deactivatesFiliale() {
        Filiale filiale = buildFiliale(true);
        when(filialeRepository.findById(filialeId)).thenReturn(Optional.of(filiale));
        when(filialeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        useCase.deactivate(filialeId);

        assertThat(filiale.isActive()).isFalse();
        verify(filialeRepository).save(filiale);
    }

    // ---- Helpers ----

    private Filiale buildFiliale(boolean active) {
        return Filiale.builder()
                .id(filialeId)
                .code("MKD")
                .nom("Menko Digitech")
                .description("Filiale technologique")
                .active(active)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
