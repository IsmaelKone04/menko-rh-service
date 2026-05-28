package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.Position;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface PositionUseCase {

    record CreatePositionCommand(
            UUID filialeId,
            UUID departmentId,
            String title,
            String code,
            String description,
            String responsibilities,
            String requiredQualifications,
            int level,
            BigDecimal minSalary,
            BigDecimal maxSalary,
            UUID createdBy
    ) {}

    record UpdatePositionCommand(
            UUID id,
            UUID filialeId,
            String title,
            String description,
            String responsibilities,
            String requiredQualifications,
            int level,
            BigDecimal minSalary,
            BigDecimal maxSalary,
            UUID updatedBy
    ) {}

    Position createPosition(CreatePositionCommand command);

    Position updatePosition(UpdatePositionCommand command);

    Position getById(UUID id, UUID filialeId);

    List<Position> listByFiliale(UUID filialeId, boolean activeOnly);

    List<Position> listByDepartment(UUID departmentId, UUID filialeId, boolean activeOnly);

    void activate(UUID id, UUID filialeId, UUID updatedBy);

    void deactivate(UUID id, UUID filialeId, UUID updatedBy);
}
