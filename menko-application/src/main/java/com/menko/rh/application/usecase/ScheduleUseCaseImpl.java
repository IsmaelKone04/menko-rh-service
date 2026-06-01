package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.DuplicateShiftAssignmentException;
import com.menko.rh.domain.exception.InvalidScheduleStatusException;
import com.menko.rh.domain.exception.WeeklyScheduleNotFoundException;
import com.menko.rh.domain.model.ScheduleStatus;
import com.menko.rh.domain.model.ShiftAssignment;
import com.menko.rh.domain.model.WeeklySchedule;
import com.menko.rh.domain.port.in.ScheduleUseCase;
import com.menko.rh.domain.port.out.ScheduleRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ScheduleUseCaseImpl implements ScheduleUseCase {

    private final ScheduleRepository scheduleRepository;

    @Override
    public WeeklySchedule createSchedule(CreateScheduleCommand command) {
        WeeklySchedule schedule = WeeklySchedule.builder()
                .id(UUID.randomUUID())
                .filialeId(command.filialeId())
                .departmentId(command.departmentId())
                .weekStart(command.weekStart())
                .status(ScheduleStatus.DRAFT)
                .createdBy(command.createdBy())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        return scheduleRepository.saveSchedule(schedule);
    }

    @Override
    @Transactional(readOnly = true)
    public WeeklySchedule getById(UUID id, UUID filialeId) {
        return findOrThrow(id, filialeId);
    }

    @Override
    public WeeklySchedule publishSchedule(UUID id, UUID filialeId) {
        WeeklySchedule schedule = findOrThrow(id, filialeId);
        if (schedule.getStatus() != ScheduleStatus.DRAFT) {
            throw new InvalidScheduleStatusException(
                    "Seul un planning en statut DRAFT peut être publié. Statut actuel : " + schedule.getStatus());
        }
        WeeklySchedule updated = schedule.toBuilder()
                .status(ScheduleStatus.PUBLISHED)
                .publishedAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        return scheduleRepository.saveSchedule(updated);
    }

    @Override
    public WeeklySchedule archiveSchedule(UUID id, UUID filialeId) {
        WeeklySchedule schedule = findOrThrow(id, filialeId);
        if (schedule.getStatus() == ScheduleStatus.ARCHIVED) {
            throw new InvalidScheduleStatusException("Le planning est déjà archivé.");
        }
        WeeklySchedule updated = schedule.toBuilder()
                .status(ScheduleStatus.ARCHIVED)
                .updatedAt(Instant.now())
                .build();
        return scheduleRepository.saveSchedule(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<WeeklySchedule> listByFiliale(UUID filialeId, ScheduleFilter filter, int page, int size) {
        return scheduleRepository.findSchedulesByFiliale(filialeId, filter, page, size);
    }

    @Override
    public ShiftAssignment assignShift(AssignShiftCommand command) {
        WeeklySchedule schedule = findOrThrow(command.scheduleId(), command.filialeId());
        if (schedule.getStatus() == ScheduleStatus.ARCHIVED) {
            throw new InvalidScheduleStatusException("Impossible d'assigner un shift à un planning archivé.");
        }
        if (scheduleRepository.assignmentExistsForEmployeeAndDay(
                command.scheduleId(), command.employeeId(), command.dayDate())) {
            throw new DuplicateShiftAssignmentException(
                    command.employeeId().toString(), command.dayDate().toString());
        }
        ShiftAssignment assignment = ShiftAssignment.builder()
                .id(UUID.randomUUID())
                .scheduleId(command.scheduleId())
                .employeeId(command.employeeId())
                .shiftTypeId(command.shiftTypeId())
                .dayDate(command.dayDate())
                .notes(command.notes())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        return scheduleRepository.saveAssignment(assignment);
    }

    @Override
    public void removeAssignment(UUID assignmentId, UUID scheduleId) {
        scheduleRepository.findAssignmentById(assignmentId)
                .filter(a -> a.getScheduleId().equals(scheduleId))
                .orElseThrow(() -> new WeeklyScheduleNotFoundException(assignmentId.toString()));
        scheduleRepository.deleteAssignment(assignmentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShiftAssignment> getAssignments(UUID scheduleId, UUID filialeId) {
        findOrThrow(scheduleId, filialeId);
        return scheduleRepository.findAssignmentsBySchedule(scheduleId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConflictInfo> detectConflicts(UUID scheduleId, UUID filialeId) {
        findOrThrow(scheduleId, filialeId);
        List<ShiftAssignment> assignments = scheduleRepository.findAssignmentsBySchedule(scheduleId);
        Map<String, Long> counts = assignments.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getEmployeeId() + "|" + a.getDayDate(),
                        Collectors.counting()));
        return counts.entrySet().stream()
                .filter(e -> e.getValue() > 1)
                .map(e -> {
                    String[] parts = e.getKey().split("\\|");
                    return new ConflictInfo(UUID.fromString(parts[0]),
                            java.time.LocalDate.parse(parts[1]),
                            "Employé assigné à plusieurs shifts ce jour");
                })
                .toList();
    }

    private WeeklySchedule findOrThrow(UUID id, UUID filialeId) {
        return scheduleRepository.findScheduleById(id)
                .filter(s -> s.getFilialeId().equals(filialeId))
                .orElseThrow(() -> new WeeklyScheduleNotFoundException(id.toString()));
    }
}
