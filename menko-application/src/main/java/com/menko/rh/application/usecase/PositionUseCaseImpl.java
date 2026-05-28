package com.menko.rh.application.usecase;

import com.menko.rh.domain.exception.PositionNotFoundException;
import com.menko.rh.domain.model.Position;
import com.menko.rh.domain.port.in.PositionUseCase;
import com.menko.rh.domain.port.out.PositionRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PositionUseCaseImpl implements PositionUseCase {

    private final PositionRepositoryPort positionRepository;

    @Override
    @Transactional
    public Position createPosition(CreatePositionCommand command) {
        Position position = Position.builder()
                .id(UUID.randomUUID())
                .filialeId(command.filialeId())
                .departmentId(command.departmentId())
                .title(command.title())
                .code(command.code().toUpperCase())
                .description(command.description())
                .responsibilities(command.responsibilities())
                .requiredQualifications(command.requiredQualifications())
                .level(command.level())
                .minSalary(command.minSalary())
                .maxSalary(command.maxSalary())
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(command.createdBy())
                .updatedBy(command.createdBy())
                .build();

        log.info("Creating position code={} in filiale={}", position.getCode(), command.filialeId());
        return positionRepository.save(position);
    }

    @Override
    @Transactional
    public Position updatePosition(UpdatePositionCommand command) {
        Position existing = positionRepository.findByIdAndFilialeId(command.id(), command.filialeId())
                .orElseThrow(() -> new PositionNotFoundException(command.id().toString()));

        Position updated = existing.toBuilder()
                .title(command.title())
                .description(command.description())
                .responsibilities(command.responsibilities())
                .requiredQualifications(command.requiredQualifications())
                .level(command.level())
                .minSalary(command.minSalary())
                .maxSalary(command.maxSalary())
                .updatedAt(LocalDateTime.now())
                .updatedBy(command.updatedBy())
                .build();

        return positionRepository.save(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public Position getById(UUID id, UUID filialeId) {
        return positionRepository.findByIdAndFilialeId(id, filialeId)
                .orElseThrow(() -> new PositionNotFoundException(id.toString()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Position> listByFiliale(UUID filialeId, boolean activeOnly) {
        if (activeOnly) {
            return positionRepository.findByFilialeIdAndActive(filialeId, true);
        }
        return positionRepository.findByFilialeId(filialeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Position> listByDepartment(UUID departmentId, UUID filialeId, boolean activeOnly) {
        if (activeOnly) {
            return positionRepository.findByDepartmentIdAndActive(departmentId, filialeId, true);
        }
        return positionRepository.findByDepartmentId(departmentId, filialeId);
    }

    @Override
    @Transactional
    public void activate(UUID id, UUID filialeId, UUID updatedBy) {
        Position position = positionRepository.findByIdAndFilialeId(id, filialeId)
                .orElseThrow(() -> new PositionNotFoundException(id.toString()));

        position.activate(updatedBy);
        positionRepository.save(position);
    }

    @Override
    @Transactional
    public void deactivate(UUID id, UUID filialeId, UUID updatedBy) {
        Position position = positionRepository.findByIdAndFilialeId(id, filialeId)
                .orElseThrow(() -> new PositionNotFoundException(id.toString()));

        position.deactivate(updatedBy);
        positionRepository.save(position);
    }
}
