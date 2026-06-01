package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.LeaveRequest;
import com.menko.rh.domain.model.LeaveRequestStatus;
import com.menko.rh.domain.port.out.LeaveRequestRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.LeaveRequestJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.LeaveRequestJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class LeaveRequestRepositoryAdapter implements LeaveRequestRepositoryPort {

    private final LeaveRequestJpaRepository leaveRequestJpaRepository;

    @Override
    public LeaveRequest save(LeaveRequest leaveRequest) {
        return toDomain(leaveRequestJpaRepository.save(toEntity(leaveRequest)));
    }

    @Override
    public Optional<LeaveRequest> findById(UUID id) {
        return leaveRequestJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public boolean existsOverlap(UUID employeeId, LocalDate startDate, LocalDate endDate, UUID excludeId) {
        return leaveRequestJpaRepository.existsOverlap(employeeId, startDate, endDate, excludeId);
    }

    @Override
    public PagedResult<LeaveRequest> findByEmployee(UUID employeeId, UUID filialeId,
                                                    LeaveRequestStatus status,
                                                    LocalDate dateFrom, LocalDate dateTo,
                                                    int page, int size) {
        Page<LeaveRequestJpaEntity> result = leaveRequestJpaRepository.findByEmployee(
                employeeId, filialeId, status, dateFrom, dateTo,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return toPagedResult(result, page, size);
    }

    @Override
    public PagedResult<LeaveRequest> findByFiliale(UUID filialeId,
                                                   LeaveRequestStatus status,
                                                   LocalDate dateFrom, LocalDate dateTo,
                                                   int page, int size) {
        Page<LeaveRequestJpaEntity> result = leaveRequestJpaRepository.findByFiliale(
                filialeId, status, dateFrom, dateTo,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return toPagedResult(result, page, size);
    }

    @Override
    public PagedResult<LeaveRequest> findPendingForManager(UUID managerId, UUID filialeId, int page, int size) {
        Page<LeaveRequestJpaEntity> result = leaveRequestJpaRepository.findPendingForManager(
                managerId, filialeId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt")));
        return toPagedResult(result, page, size);
    }

    // ---- Mappers ----

    private LeaveRequest toDomain(LeaveRequestJpaEntity e) {
        return LeaveRequest.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .filialeId(e.getFilialeId())
                .leaveTypeId(e.getLeaveTypeId())
                .startDate(e.getStartDate())
                .endDate(e.getEndDate())
                .daysCount(e.getDaysCount())
                .halfDay(e.isHalfDay())
                .halfDayPeriod(e.getHalfDayPeriod())
                .reason(e.getReason())
                .status(e.getStatus())
                .managerId(e.getManagerId())
                .managerComment(e.getManagerComment())
                .managerValidatedAt(e.getManagerValidatedAt())
                .rhId(e.getRhId())
                .rhComment(e.getRhComment())
                .rhValidatedAt(e.getRhValidatedAt())
                .attachmentPath(e.getAttachmentPath())
                .createdBy(e.getCreatedBy())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private LeaveRequestJpaEntity toEntity(LeaveRequest r) {
        return LeaveRequestJpaEntity.builder()
                .id(r.getId())
                .employeeId(r.getEmployeeId())
                .filialeId(r.getFilialeId())
                .leaveTypeId(r.getLeaveTypeId())
                .startDate(r.getStartDate())
                .endDate(r.getEndDate())
                .daysCount(r.getDaysCount())
                .halfDay(r.isHalfDay())
                .halfDayPeriod(r.getHalfDayPeriod())
                .reason(r.getReason())
                .status(r.getStatus())
                .managerId(r.getManagerId())
                .managerComment(r.getManagerComment())
                .managerValidatedAt(r.getManagerValidatedAt())
                .rhId(r.getRhId())
                .rhComment(r.getRhComment())
                .rhValidatedAt(r.getRhValidatedAt())
                .attachmentPath(r.getAttachmentPath())
                .createdBy(r.getCreatedBy())
                .build();
    }

    private PagedResult<LeaveRequest> toPagedResult(Page<LeaveRequestJpaEntity> page, int pageNum, int size) {
        return new PagedResult<>(
                page.getContent().stream().map(this::toDomain).toList(),
                page.getTotalElements(),
                page.getTotalPages(),
                pageNum, size);
    }
}
