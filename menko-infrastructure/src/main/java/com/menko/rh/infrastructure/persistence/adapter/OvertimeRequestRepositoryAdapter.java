package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.OvertimeRequest;
import com.menko.rh.domain.model.OvertimeStatus;
import com.menko.rh.domain.port.out.OvertimeRequestRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.OvertimeRequestJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.OvertimeRequestJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OvertimeRequestRepositoryAdapter implements OvertimeRequestRepositoryPort {

    private final OvertimeRequestJpaRepository overtimeRequestJpaRepository;

    @Override
    public OvertimeRequest save(OvertimeRequest overtimeRequest) {
        return toDomain(overtimeRequestJpaRepository.save(toEntity(overtimeRequest)));
    }

    @Override
    public Optional<OvertimeRequest> findById(UUID id) {
        return overtimeRequestJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public PagedResult<OvertimeRequest> findByEmployee(UUID employeeId, UUID filialeId,
                                                       OvertimeStatus status, int page, int size) {
        Page<OvertimeRequestJpaEntity> result = overtimeRequestJpaRepository.findByEmployee(
                employeeId, filialeId, status,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "date")));
        return toPagedResult(result, page, size);
    }

    @Override
    public PagedResult<OvertimeRequest> findByFiliale(UUID filialeId, OvertimeStatus status, int page, int size) {
        Page<OvertimeRequestJpaEntity> result = overtimeRequestJpaRepository.findByFiliale(
                filialeId, status,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "date")));
        return toPagedResult(result, page, size);
    }

    @Override
    public PagedResult<OvertimeRequest> findPendingForManager(UUID managerId, UUID filialeId, int page, int size) {
        Page<OvertimeRequestJpaEntity> result = overtimeRequestJpaRepository.findPendingForManager(
                managerId, filialeId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "date")));
        return toPagedResult(result, page, size);
    }

    // ---- Mappers ----

    private OvertimeRequest toDomain(OvertimeRequestJpaEntity e) {
        return OvertimeRequest.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .filialeId(e.getFilialeId())
                .date(e.getDate())
                .plannedHours(e.getPlannedHours())
                .actualHours(e.getActualHours())
                .reason(e.getReason())
                .status(e.getStatus())
                .managerId(e.getManagerId())
                .managerComment(e.getManagerComment())
                .validatedAt(e.getValidatedAt())
                .createdBy(e.getCreatedBy())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private OvertimeRequestJpaEntity toEntity(OvertimeRequest o) {
        return OvertimeRequestJpaEntity.builder()
                .id(o.getId())
                .employeeId(o.getEmployeeId())
                .filialeId(o.getFilialeId())
                .date(o.getDate())
                .plannedHours(o.getPlannedHours())
                .actualHours(o.getActualHours())
                .reason(o.getReason())
                .status(o.getStatus())
                .managerId(o.getManagerId())
                .managerComment(o.getManagerComment())
                .validatedAt(o.getValidatedAt())
                .createdBy(o.getCreatedBy())
                .build();
    }

    private PagedResult<OvertimeRequest> toPagedResult(Page<OvertimeRequestJpaEntity> page, int pageNum, int size) {
        return new PagedResult<>(
                page.getContent().stream().map(this::toDomain).toList(),
                page.getTotalElements(),
                page.getTotalPages(),
                pageNum, size);
    }
}
