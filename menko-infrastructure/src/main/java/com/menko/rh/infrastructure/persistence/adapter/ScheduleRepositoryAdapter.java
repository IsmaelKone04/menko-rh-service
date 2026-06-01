package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.ShiftAssignment;
import com.menko.rh.domain.model.WeeklySchedule;
import com.menko.rh.domain.port.in.ScheduleUseCase.ScheduleFilter;
import com.menko.rh.domain.port.out.ScheduleRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.ShiftAssignmentJpaEntity;
import com.menko.rh.infrastructure.persistence.entity.WeeklyScheduleJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.ShiftAssignmentJpaRepository;
import com.menko.rh.infrastructure.persistence.repository.WeeklyScheduleJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ScheduleRepositoryAdapter implements ScheduleRepository {

    private final WeeklyScheduleJpaRepository  scheduleRepo;
    private final ShiftAssignmentJpaRepository assignmentRepo;

    @Override
    public WeeklySchedule saveSchedule(WeeklySchedule schedule) {
        return toDomain(scheduleRepo.save(toEntity(schedule)));
    }

    @Override
    public Optional<WeeklySchedule> findScheduleById(UUID id) {
        return scheduleRepo.findById(id).map(this::toDomain);
    }

    @Override
    public PagedResult<WeeklySchedule> findSchedulesByFiliale(UUID filialeId, ScheduleFilter filter, int page, int size) {
        UUID departmentId = filter != null ? filter.departmentId() : null;
        LocalDate weekStart = filter != null ? filter.weekStart() : null;
        Page<WeeklyScheduleJpaEntity> result = scheduleRepo.findByFilter(
                filialeId, departmentId, weekStart, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public boolean scheduleExistsForWeek(UUID filialeId, UUID departmentId, LocalDate weekStart) {
        return scheduleRepo.existsByFilialeIdAndDepartmentIdAndWeekStart(filialeId, departmentId, weekStart);
    }

    @Override
    public ShiftAssignment saveAssignment(ShiftAssignment assignment) {
        return toDomain(assignmentRepo.save(toEntity(assignment)));
    }

    @Override
    public Optional<ShiftAssignment> findAssignmentById(UUID id) {
        return assignmentRepo.findById(id).map(this::toDomain);
    }

    @Override
    public List<ShiftAssignment> findAssignmentsBySchedule(UUID scheduleId) {
        return assignmentRepo.findByScheduleId(scheduleId).stream().map(this::toDomain).toList();
    }

    @Override
    public boolean assignmentExistsForEmployeeAndDay(UUID scheduleId, UUID employeeId, LocalDate dayDate) {
        return assignmentRepo.existsByScheduleIdAndEmployeeIdAndDayDate(scheduleId, employeeId, dayDate);
    }

    @Override
    public void deleteAssignment(UUID assignmentId) {
        assignmentRepo.deleteById(assignmentId);
    }

    private WeeklySchedule toDomain(WeeklyScheduleJpaEntity e) {
        return WeeklySchedule.builder()
                .id(e.getId())
                .filialeId(e.getFilialeId())
                .departmentId(e.getDepartmentId())
                .weekStart(e.getWeekStart())
                .status(e.getStatus())
                .createdBy(e.getCreatedBy())
                .publishedAt(e.getPublishedAt())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private WeeklyScheduleJpaEntity toEntity(WeeklySchedule s) {
        return WeeklyScheduleJpaEntity.builder()
                .id(s.getId())
                .filialeId(s.getFilialeId())
                .departmentId(s.getDepartmentId())
                .weekStart(s.getWeekStart())
                .status(s.getStatus())
                .createdBy(s.getCreatedBy())
                .publishedAt(s.getPublishedAt())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }

    private ShiftAssignment toDomain(ShiftAssignmentJpaEntity e) {
        return ShiftAssignment.builder()
                .id(e.getId())
                .scheduleId(e.getScheduleId())
                .employeeId(e.getEmployeeId())
                .shiftTypeId(e.getShiftTypeId())
                .dayDate(e.getDayDate())
                .notes(e.getNotes())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private ShiftAssignmentJpaEntity toEntity(ShiftAssignment a) {
        return ShiftAssignmentJpaEntity.builder()
                .id(a.getId())
                .scheduleId(a.getScheduleId())
                .employeeId(a.getEmployeeId())
                .shiftTypeId(a.getShiftTypeId())
                .dayDate(a.getDayDate())
                .notes(a.getNotes())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }
}
