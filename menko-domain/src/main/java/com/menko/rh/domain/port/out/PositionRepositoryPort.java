package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.Position;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PositionRepositoryPort {

    Position save(Position position);

    Optional<Position> findById(UUID id);

    Optional<Position> findByIdAndFilialeId(UUID id, UUID filialeId);

    Optional<Position> findByCodeAndFilialeId(String code, UUID filialeId);

    boolean existsByCodeAndFilialeId(String code, UUID filialeId);

    List<Position> findByFilialeId(UUID filialeId);

    List<Position> findByFilialeIdAndActive(UUID filialeId, boolean active);

    List<Position> findByDepartmentId(UUID departmentId, UUID filialeId);

    List<Position> findByDepartmentIdAndActive(UUID departmentId, UUID filialeId, boolean active);

    void delete(UUID id);
}
