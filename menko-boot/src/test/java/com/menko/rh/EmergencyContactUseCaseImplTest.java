package com.menko.rh;

import com.menko.rh.application.usecase.EmergencyContactUseCaseImpl;
import com.menko.rh.domain.exception.EmergencyContactNotFoundException;
import com.menko.rh.domain.exception.EmployeeNotFoundException;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.EmergencyContactUseCase;
import com.menko.rh.domain.port.out.EmergencyContactRepositoryPort;
import com.menko.rh.domain.port.out.EmployeeRepositoryPort;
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
@DisplayName("Tests unitaires — EmergencyContactUseCaseImpl")
class EmergencyContactUseCaseImplTest {

    @Mock
    private EmergencyContactRepositoryPort contactRepository;
    @Mock
    private EmployeeRepositoryPort employeeRepository;

    private EmergencyContactUseCaseImpl useCase;

    private final UUID filialeId = UUID.randomUUID();
    private final UUID employeeId = UUID.randomUUID();
    private final UUID contactId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new EmergencyContactUseCaseImpl(contactRepository, employeeRepository);
    }

    @Test
    @DisplayName("create — avec primary=true, clearPrimary est appelé avant sauvegarde")
    void create_withPrimary_clearsPreviousPrimary() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(contactRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new EmergencyContactUseCase.CreateEmergencyContactCommand(
                employeeId, filialeId, "Mama Koné", "Mère",
                "+237670000002", null, null, true);

        useCase.create(command);

        verify(contactRepository).clearPrimaryForEmployee(employeeId);
    }

    @Test
    @DisplayName("create — avec primary=false, clearPrimary n'est PAS appelé")
    void create_withoutPrimary_doesNotClearPrimary() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(contactRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new EmergencyContactUseCase.CreateEmergencyContactCommand(
                employeeId, filialeId, "Mama Koné", "Mère",
                "+237670000002", null, null, false);

        useCase.create(command);

        verify(contactRepository, never()).clearPrimaryForEmployee(any());
    }

    @Test
    @DisplayName("create — lève EmployeeNotFoundException si employé introuvable")
    void create_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        var command = new EmergencyContactUseCase.CreateEmergencyContactCommand(
                employeeId, filialeId, "X", "Mère", "+237670000002", null, null, false);

        assertThatThrownBy(() -> useCase.create(command))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    @DisplayName("create — retourne le contact créé avec les champs corrects")
    void create_returnsSavedContact() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(contactRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new EmergencyContactUseCase.CreateEmergencyContactCommand(
                employeeId, filialeId, "Papa Koné", "Père",
                "+237670000099", null, "papa@mail.cm", false);

        EmergencyContact result = useCase.create(command);

        assertThat(result.getName()).isEqualTo("Papa Koné");
        assertThat(result.getRelationship()).isEqualTo("Père");
        assertThat(result.getEmployeeId()).isEqualTo(employeeId);
        assertThat(result.isPrimary()).isFalse();
    }

    @Test
    @DisplayName("update — lève EmployeeNotFoundException si employé introuvable")
    void update_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        var command = new EmergencyContactUseCase.UpdateEmergencyContactCommand(
                contactId, employeeId, filialeId, "X", "Y", "+237670000002", null, null);

        assertThatThrownBy(() -> useCase.update(command))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    @DisplayName("update — lève EmergencyContactNotFoundException si contact introuvable")
    void update_throwsWhenContactNotFound() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(contactRepository.findByIdAndEmployeeId(contactId, employeeId)).thenReturn(Optional.empty());

        var command = new EmergencyContactUseCase.UpdateEmergencyContactCommand(
                contactId, employeeId, filialeId, "X", "Y", "+237670000002", null, null);

        assertThatThrownBy(() -> useCase.update(command))
                .isInstanceOf(EmergencyContactNotFoundException.class);
    }

    @Test
    @DisplayName("listByEmployee — lève EmployeeNotFoundException si employé introuvable")
    void listByEmployee_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.listByEmployee(employeeId, filialeId))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    @DisplayName("listByEmployee — retourne les contacts si employé trouvé")
    void listByEmployee_returnsContacts() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(contactRepository.findByEmployeeId(employeeId)).thenReturn(List.of(buildContact()));

        List<EmergencyContact> result = useCase.listByEmployee(employeeId, filialeId);

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("setPrimary — efface l'ancien principal et marque le nouveau")
    void setPrimary_clearsAndSetsNew() {
        EmergencyContact contact = buildContact();
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(contactRepository.findByIdAndEmployeeId(contactId, employeeId))
                .thenReturn(Optional.of(contact));

        useCase.setPrimary(contactId, employeeId, filialeId);

        verify(contactRepository).clearPrimaryForEmployee(employeeId);
        ArgumentCaptor<EmergencyContact> captor = ArgumentCaptor.forClass(EmergencyContact.class);
        verify(contactRepository).save(captor.capture());
        assertThat(captor.getValue().isPrimary()).isTrue();
    }

    @Test
    @DisplayName("delete — supprime si contact et employé trouvés")
    void delete_deletesContact() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(contactRepository.findByIdAndEmployeeId(contactId, employeeId))
                .thenReturn(Optional.of(buildContact()));

        useCase.delete(contactId, employeeId, filialeId);

        verify(contactRepository).delete(contactId);
    }

    @Test
    @DisplayName("delete — lève EmergencyContactNotFoundException si contact introuvable")
    void delete_throwsWhenContactNotFound() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(contactRepository.findByIdAndEmployeeId(contactId, employeeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.delete(contactId, employeeId, filialeId))
                .isInstanceOf(EmergencyContactNotFoundException.class);
    }

    private Employee buildEmployee() {
        return Employee.builder()
                .id(employeeId)
                .filialeId(filialeId)
                .employeeNumber("MKD-2026-0001")
                .firstName("Ismael")
                .lastName("Koné")
                .professionalEmail("ismael@menko.cm")
                .hireDate(LocalDate.of(2024, 1, 1))
                .contractType(ContractType.CDI)
                .contractStartDate(LocalDate.of(2024, 1, 1))
                .employmentStatus(EmploymentStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private EmergencyContact buildContact() {
        return EmergencyContact.builder()
                .id(contactId)
                .employeeId(employeeId)
                .name("Mama Koné")
                .relationship("Mère")
                .phonePrimary("+237670000002")
                .primary(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
