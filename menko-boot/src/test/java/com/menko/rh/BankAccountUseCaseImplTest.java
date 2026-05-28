package com.menko.rh;

import com.menko.rh.application.usecase.BankAccountUseCaseImpl;
import com.menko.rh.domain.exception.BankAccountNotFoundException;
import com.menko.rh.domain.exception.EmployeeNotFoundException;
import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.BankAccountUseCase;
import com.menko.rh.domain.port.out.BankAccountRepositoryPort;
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
@DisplayName("Tests unitaires — BankAccountUseCaseImpl")
class BankAccountUseCaseImplTest {

    @Mock
    private BankAccountRepositoryPort bankAccountRepository;
    @Mock
    private EmployeeRepositoryPort employeeRepository;

    private BankAccountUseCaseImpl useCase;

    private final UUID filialeId = UUID.randomUUID();
    private final UUID employeeId = UUID.randomUUID();
    private final UUID accountId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new BankAccountUseCaseImpl(bankAccountRepository, employeeRepository);
    }

    @Test
    @DisplayName("create — avec primary=true, clearPrimary est appelé avant sauvegarde")
    void create_withPrimary_clearsPreviousPrimary() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(bankAccountRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new BankAccountUseCase.CreateBankAccountCommand(
                employeeId, filialeId, "Afriland First Bank", "Ismael Koné",
                "123456789", "CM21 1234 5678", "AFRILAND", "Agence Centre", true, userId);

        useCase.create(command);

        verify(bankAccountRepository).clearPrimaryForEmployee(employeeId);
    }

    @Test
    @DisplayName("create — avec primary=false, clearPrimary n'est PAS appelé")
    void create_withoutPrimary_doesNotClearPrimary() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(bankAccountRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new BankAccountUseCase.CreateBankAccountCommand(
                employeeId, filialeId, "SCB", "Ismael Koné",
                "987654321", null, null, null, false, userId);

        useCase.create(command);

        verify(bankAccountRepository, never()).clearPrimaryForEmployee(any());
    }

    @Test
    @DisplayName("create — lève EmployeeNotFoundException si employé introuvable")
    void create_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        var command = new BankAccountUseCase.CreateBankAccountCommand(
                employeeId, filialeId, "Bank", "Name", "ACC", null, null, null, false, userId);

        assertThatThrownBy(() -> useCase.create(command))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    @DisplayName("create — retourne le compte créé avec active=true")
    void create_returnsSavedAccountWithActiveTrue() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(bankAccountRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new BankAccountUseCase.CreateBankAccountCommand(
                employeeId, filialeId, "Afriland", "Ismael Koné",
                "ACC-001", null, null, null, false, userId);

        BankAccount result = useCase.create(command);

        assertThat(result.isActive()).isTrue();
        assertThat(result.getBankName()).isEqualTo("Afriland");
        assertThat(result.getEmployeeId()).isEqualTo(employeeId);
    }

    @Test
    @DisplayName("update — lève EmployeeNotFoundException si employé introuvable")
    void update_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        var command = new BankAccountUseCase.UpdateBankAccountCommand(
                accountId, employeeId, filialeId, "Bank", "Name", "ACC", null, null, null, userId);

        assertThatThrownBy(() -> useCase.update(command))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    @DisplayName("update — lève BankAccountNotFoundException si compte introuvable")
    void update_throwsWhenAccountNotFound() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(bankAccountRepository.findByIdAndEmployeeId(accountId, employeeId)).thenReturn(Optional.empty());

        var command = new BankAccountUseCase.UpdateBankAccountCommand(
                accountId, employeeId, filialeId, "Bank", "Name", "ACC", null, null, null, userId);

        assertThatThrownBy(() -> useCase.update(command))
                .isInstanceOf(BankAccountNotFoundException.class);
    }

    @Test
    @DisplayName("update — met à jour les champs bancaires")
    void update_updatesFields() {
        BankAccount existing = buildAccount(false);
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(bankAccountRepository.findByIdAndEmployeeId(accountId, employeeId))
                .thenReturn(Optional.of(existing));
        when(bankAccountRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new BankAccountUseCase.UpdateBankAccountCommand(
                accountId, employeeId, filialeId, "Nouvelle Banque", "Ismael K.",
                "NEW-ACC-001", "CM21-NEW", "NEWBIC", "Agence Nord", userId);

        BankAccount result = useCase.update(command);

        assertThat(result.getBankName()).isEqualTo("Nouvelle Banque");
        assertThat(result.getAccountNumber()).isEqualTo("NEW-ACC-001");
    }

    @Test
    @DisplayName("listByEmployee — lève EmployeeNotFoundException si employé introuvable")
    void listByEmployee_throwsWhenEmployeeNotFound() {
        when(employeeRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.listByEmployee(employeeId, filialeId))
                .isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    @DisplayName("listByEmployee — retourne les comptes si employé trouvé")
    void listByEmployee_returnsAccounts() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(bankAccountRepository.findByEmployeeId(employeeId)).thenReturn(List.of(buildAccount(true)));

        List<BankAccount> result = useCase.listByEmployee(employeeId, filialeId);

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("setPrimary — clearPrimary puis markAsPrimary sur le compte cible")
    void setPrimary_clearsAndSetsPrimary() {
        BankAccount account = buildAccount(false);
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(bankAccountRepository.findByIdAndEmployeeId(accountId, employeeId))
                .thenReturn(Optional.of(account));

        useCase.setPrimary(accountId, employeeId, filialeId, userId);

        verify(bankAccountRepository).clearPrimaryForEmployee(employeeId);
        ArgumentCaptor<BankAccount> captor = ArgumentCaptor.forClass(BankAccount.class);
        verify(bankAccountRepository).save(captor.capture());
        assertThat(captor.getValue().isPrimary()).isTrue();
    }

    @Test
    @DisplayName("deactivate — passe active à false sur le compte cible")
    void deactivate_setsActiveFalse() {
        BankAccount account = buildAccount(false);
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(bankAccountRepository.findByIdAndEmployeeId(accountId, employeeId))
                .thenReturn(Optional.of(account));

        useCase.deactivate(accountId, employeeId, filialeId, userId);

        ArgumentCaptor<BankAccount> captor = ArgumentCaptor.forClass(BankAccount.class);
        verify(bankAccountRepository).save(captor.capture());
        assertThat(captor.getValue().isActive()).isFalse();
    }

    @Test
    @DisplayName("deactivate — lève BankAccountNotFoundException si compte introuvable")
    void deactivate_throwsWhenAccountNotFound() {
        when(employeeRepository.findByIdAndFilialeId(employeeId, filialeId))
                .thenReturn(Optional.of(buildEmployee()));
        when(bankAccountRepository.findByIdAndEmployeeId(accountId, employeeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.deactivate(accountId, employeeId, filialeId, userId))
                .isInstanceOf(BankAccountNotFoundException.class);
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

    private BankAccount buildAccount(boolean primary) {
        return BankAccount.builder()
                .id(accountId)
                .employeeId(employeeId)
                .bankName("Afriland First Bank")
                .accountHolderName("Ismael Koné")
                .accountNumber("123456789")
                .primary(primary)
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(userId)
                .updatedBy(userId)
                .build();
    }
}
