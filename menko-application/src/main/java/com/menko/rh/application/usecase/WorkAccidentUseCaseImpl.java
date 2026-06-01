package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.WorkAccidentNotFoundException;
import com.menko.rh.domain.model.WorkAccident;
import com.menko.rh.domain.model.WorkAccidentStatus;
import com.menko.rh.domain.port.in.WorkAccidentUseCase;
import com.menko.rh.domain.port.out.WorkAccidentRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class WorkAccidentUseCaseImpl implements WorkAccidentUseCase {

    private final WorkAccidentRepository workAccidentRepository;

    @Override
    public WorkAccident declareAccident(DeclareAccidentCommand command) {
        WorkAccident accident = WorkAccident.builder()
                .id(UUID.randomUUID())
                .employeeId(command.employeeId())
                .filialeId(command.filialeId())
                .accidentDate(command.accidentDate())
                .declarationDate(command.declarationDate())
                .description(command.description())
                .severity(command.severity())
                .workStoppageDays(command.workStoppageDays())
                .witnessNames(command.witnessNames())
                .location(command.location())
                .cnpsDeclared(false)
                .status(WorkAccidentStatus.DECLARED)
                .createdBy(command.createdBy())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        return workAccidentRepository.save(accident);
    }

    @Override
    public WorkAccident updateAccident(UUID id, UUID filialeId, UpdateAccidentCommand command) {
        WorkAccident accident = findOrThrow(id, filialeId);
        WorkAccident updated = accident.toBuilder()
                .description(command.description())
                .severity(command.severity())
                .workStoppageDays(command.workStoppageDays())
                .witnessNames(command.witnessNames())
                .location(command.location())
                .updatedAt(Instant.now())
                .build();
        return workAccidentRepository.save(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkAccident getById(UUID id, UUID filialeId) {
        return findOrThrow(id, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkAccident> listByEmployee(UUID employeeId, UUID filialeId) {
        return workAccidentRepository.findByEmployee(employeeId, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<WorkAccident> listByFiliale(UUID filialeId, AccidentFilter filter, int page, int size) {
        return workAccidentRepository.findByFiliale(filialeId, filter, page, size);
    }

    @Override
    public WorkAccident updateStatus(UUID id, UUID filialeId, WorkAccidentStatus status) {
        WorkAccident accident = findOrThrow(id, filialeId);
        WorkAccident updated = accident.toBuilder()
                .status(status)
                .updatedAt(Instant.now())
                .build();
        return workAccidentRepository.save(updated);
    }

    @Override
    public WorkAccident declareToCnps(UUID id, UUID filialeId) {
        WorkAccident accident = findOrThrow(id, filialeId);
        WorkAccident updated = accident.toBuilder()
                .cnpsDeclared(true)
                .cnpsDeclarationDate(LocalDate.now())
                .updatedAt(Instant.now())
                .build();
        return workAccidentRepository.save(updated);
    }

    private WorkAccident findOrThrow(UUID id, UUID filialeId) {
        return workAccidentRepository.findById(id)
                .filter(a -> a.getFilialeId().equals(filialeId))
                .orElseThrow(() -> new WorkAccidentNotFoundException(id.toString()));
    }
}
