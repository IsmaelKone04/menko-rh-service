package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.WorkAccident;
import com.menko.rh.domain.port.in.WorkAccidentUseCase.AccidentFilter;
import com.menko.rh.domain.port.out.WorkAccidentRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.WorkAccidentJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.WorkAccidentJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class WorkAccidentRepositoryAdapter implements WorkAccidentRepository {

    private final WorkAccidentJpaRepository jpaRepository;

    @Override
    public WorkAccident save(WorkAccident accident) {
        return toDomain(jpaRepository.save(toEntity(accident)));
    }

    @Override
    public Optional<WorkAccident> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<WorkAccident> findByEmployee(UUID employeeId, UUID filialeId) {
        return jpaRepository.findByEmployeeIdAndFilialeId(employeeId, filialeId)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public PagedResult<WorkAccident> findByFiliale(UUID filialeId, AccidentFilter filter, int page, int size) {
        Page<WorkAccidentJpaEntity> result = jpaRepository.findByFilter(
                filialeId,
                filter != null ? filter.employeeId() : null,
                filter != null ? filter.severity() : null,
                filter != null ? filter.status() : null,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "accidentDate")));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    private WorkAccident toDomain(WorkAccidentJpaEntity e) {
        return WorkAccident.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .filialeId(e.getFilialeId())
                .accidentDate(e.getAccidentDate())
                .declarationDate(e.getDeclarationDate())
                .description(e.getDescription())
                .severity(e.getSeverity())
                .workStoppageDays(e.getWorkStoppageDays())
                .witnessNames(e.getWitnessNames())
                .location(e.getLocation())
                .cnpsDeclared(e.isCnpsDeclared())
                .cnpsDeclarationDate(e.getCnpsDeclarationDate())
                .status(e.getStatus())
                .createdBy(e.getCreatedBy())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private WorkAccidentJpaEntity toEntity(WorkAccident a) {
        return WorkAccidentJpaEntity.builder()
                .id(a.getId())
                .employeeId(a.getEmployeeId())
                .filialeId(a.getFilialeId())
                .accidentDate(a.getAccidentDate())
                .declarationDate(a.getDeclarationDate())
                .description(a.getDescription())
                .severity(a.getSeverity())
                .workStoppageDays(a.getWorkStoppageDays())
                .witnessNames(a.getWitnessNames())
                .location(a.getLocation())
                .cnpsDeclared(a.isCnpsDeclared())
                .cnpsDeclarationDate(a.getCnpsDeclarationDate())
                .status(a.getStatus())
                .createdBy(a.getCreatedBy())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }
}
