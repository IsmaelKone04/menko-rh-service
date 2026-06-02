package com.menko.rh;

import com.menko.rh.application.usecase.PayrollElementUseCaseImpl;
import com.menko.rh.domain.exception.PayrollElementNotFoundException;
import com.menko.rh.domain.model.PayrollElement;
import com.menko.rh.domain.model.PayrollElementType;
import com.menko.rh.domain.port.in.PayrollElementUseCase;
import com.menko.rh.domain.port.out.PayrollElementRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
@DisplayName("Tests unitaires — PayrollElementUseCaseImpl")
class PayrollElementUseCaseImplTest {

    @Mock private PayrollElementRepositoryPort payrollElementRepository;

    private PayrollElementUseCaseImpl useCase;

    private final UUID elementId = UUID.randomUUID();
    private final UUID employeeId = UUID.randomUUID();
    private final UUID filialeId = UUID.randomUUID();
    private final UUID createdBy = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new PayrollElementUseCaseImpl(payrollElementRepository);
    }

    @Test
    @DisplayName("create — sauvegarde l'élément de paie avec les valeurs du command")
    void create_savesPayrollElement() {
        when(payrollElementRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PayrollElement result = useCase.create(buildCreateCommand());

        assertThat(result.employeeId()).isEqualTo(employeeId);
        assertThat(result.elementType()).isEqualTo(PayrollElementType.BONUS);
        assertThat(result.label()).isEqualTo("Prime de performance");
        assertThat(result.amount()).isEqualByComparingTo(BigDecimal.valueOf(150000));
        assertThat(result.year()).isEqualTo(2026);
        assertThat(result.month()).isEqualTo(6);
    }

    @Test
    @DisplayName("getById — retourne l'élément si trouvé")
    void getById_returnsWhenFound() {
        PayrollElement element = buildElement();
        when(payrollElementRepository.findByIdAndFilialeId(elementId, filialeId)).thenReturn(Optional.of(element));

        PayrollElement result = useCase.getById(elementId, filialeId);

        assertThat(result.id()).isEqualTo(elementId);
    }

    @Test
    @DisplayName("getById — lève PayrollElementNotFoundException si introuvable")
    void getById_throwsWhenNotFound() {
        when(payrollElementRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getById(elementId, filialeId))
                .isInstanceOf(PayrollElementNotFoundException.class);
    }

    @Test
    @DisplayName("update — met à jour le montant et le libellé")
    void update_updatesAmountAndLabel() {
        PayrollElement existing = buildElement();
        when(payrollElementRepository.findByIdAndFilialeId(elementId, filialeId)).thenReturn(Optional.of(existing));
        when(payrollElementRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new PayrollElementUseCase.UpdatePayrollElementCommand(
                PayrollElementType.DEDUCTION, "Retenue avance", BigDecimal.valueOf(50000), "Remboursement avance");

        PayrollElement result = useCase.update(elementId, filialeId, command);

        assertThat(result.elementType()).isEqualTo(PayrollElementType.DEDUCTION);
        assertThat(result.label()).isEqualTo("Retenue avance");
        assertThat(result.amount()).isEqualByComparingTo(BigDecimal.valueOf(50000));
    }

    @Test
    @DisplayName("update — conserve les valeurs existantes si command.amount est null")
    void update_keepsExistingAmountWhenNull() {
        PayrollElement existing = buildElement();
        when(payrollElementRepository.findByIdAndFilialeId(elementId, filialeId)).thenReturn(Optional.of(existing));
        when(payrollElementRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new PayrollElementUseCase.UpdatePayrollElementCommand(null, null, null, null);

        PayrollElement result = useCase.update(elementId, filialeId, command);

        assertThat(result.amount()).isEqualByComparingTo(existing.amount());
        assertThat(result.label()).isEqualTo(existing.label());
    }

    @Test
    @DisplayName("delete — lève PayrollElementNotFoundException si introuvable")
    void delete_throwsWhenNotFound() {
        when(payrollElementRepository.findByIdAndFilialeId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.delete(elementId, filialeId))
                .isInstanceOf(PayrollElementNotFoundException.class);

        verify(payrollElementRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete — supprime si trouvé")
    void delete_deletesWhenFound() {
        when(payrollElementRepository.findByIdAndFilialeId(elementId, filialeId)).thenReturn(Optional.of(buildElement()));

        useCase.delete(elementId, filialeId);

        verify(payrollElementRepository).deleteById(elementId);
    }

    @Test
    @DisplayName("listByFilialeAndPeriod — calcule totalPages correctement")
    void listByFilialeAndPeriod_calculatesTotalPages() {
        when(payrollElementRepository.findByFilialeAndPeriodPaged(eq(filialeId), eq(2026), eq(6), eq(0), eq(10)))
                .thenReturn(List.of(buildElement(), buildElement()));
        when(payrollElementRepository.countByFilialeAndPeriod(filialeId, 2026, 6)).thenReturn(25L);

        var result = useCase.listByFilialeAndPeriod(filialeId, 2026, 6, 0, 10);

        assertThat(result.totalElements()).isEqualTo(25L);
        assertThat(result.totalPages()).isEqualTo(3);
        assertThat(result.content()).hasSize(2);
    }

    // ---- Helpers ----

    private PayrollElementUseCase.CreatePayrollElementCommand buildCreateCommand() {
        return new PayrollElementUseCase.CreatePayrollElementCommand(
                employeeId, filialeId, 2026, 6,
                PayrollElementType.BONUS, "Prime de performance",
                BigDecimal.valueOf(150000), "Prime Q2 2026", createdBy);
    }

    private PayrollElement buildElement() {
        return new PayrollElement(
                elementId, employeeId, filialeId, 2026, 6,
                PayrollElementType.BONUS, "Prime de performance",
                BigDecimal.valueOf(150000), "Prime Q2 2026",
                createdBy, LocalDateTime.now(), null);
    }
}
