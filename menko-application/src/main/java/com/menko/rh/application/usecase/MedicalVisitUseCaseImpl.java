package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.MedicalVisitNotFoundException;
import com.menko.rh.domain.model.MedicalVisit;
import com.menko.rh.domain.port.in.MedicalVisitUseCase;
import com.menko.rh.domain.port.out.MedicalVisitRepository;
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
public class MedicalVisitUseCaseImpl implements MedicalVisitUseCase {

    private final MedicalVisitRepository medicalVisitRepository;

    @Override
    public MedicalVisit createVisit(CreateVisitCommand command) {
        MedicalVisit visit = MedicalVisit.builder()
                .id(UUID.randomUUID())
                .employeeId(command.employeeId())
                .filialeId(command.filialeId())
                .visitDate(command.visitDate())
                .visitType(command.visitType())
                .result(command.result())
                .doctorName(command.doctorName())
                .nextVisitDate(command.nextVisitDate())
                .restrictions(command.restrictions())
                .notes(command.notes())
                .createdBy(command.createdBy())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        return medicalVisitRepository.save(visit);
    }

    @Override
    public MedicalVisit updateVisit(UUID id, UUID filialeId, UpdateVisitCommand command) {
        MedicalVisit visit = findOrThrow(id, filialeId);
        MedicalVisit updated = visit.toBuilder()
                .result(command.result())
                .doctorName(command.doctorName())
                .nextVisitDate(command.nextVisitDate())
                .restrictions(command.restrictions())
                .notes(command.notes())
                .updatedAt(Instant.now())
                .build();
        return medicalVisitRepository.save(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public MedicalVisit getById(UUID id, UUID filialeId) {
        return findOrThrow(id, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicalVisit> listByEmployee(UUID employeeId, UUID filialeId) {
        return medicalVisitRepository.findByEmployee(employeeId, filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<MedicalVisit> listByFiliale(UUID filialeId, VisitFilter filter, int page, int size) {
        return medicalVisitRepository.findByFiliale(filialeId, filter, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicalVisit> listExpiring(UUID filialeId, int daysAhead) {
        LocalDate cutoff = LocalDate.now().plusDays(daysAhead);
        return medicalVisitRepository.findExpiring(filialeId, cutoff);
    }

    private MedicalVisit findOrThrow(UUID id, UUID filialeId) {
        return medicalVisitRepository.findById(id)
                .filter(v -> v.getFilialeId().equals(filialeId))
                .orElseThrow(() -> new MedicalVisitNotFoundException(id.toString()));
    }
}
