package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.MedicalVisit;
import com.menko.rh.domain.port.in.MedicalVisitUseCase.VisitFilter;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MedicalVisitRepository {
    MedicalVisit save(MedicalVisit visit);
    Optional<MedicalVisit> findById(UUID id);
    List<MedicalVisit> findByEmployee(UUID employeeId, UUID filialeId);
    PagedResult<MedicalVisit> findByFiliale(UUID filialeId, VisitFilter filter, int page, int size);
    List<MedicalVisit> findExpiring(UUID filialeId, LocalDate before);
}
