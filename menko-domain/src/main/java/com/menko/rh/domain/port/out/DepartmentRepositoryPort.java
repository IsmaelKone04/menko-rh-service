package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.Department;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DepartmentRepositoryPort {

    Department save(Department department);

    Optional<Department> findById(UUID id);

    Optional<Department> findByIdAndFilialeId(UUID id, UUID filialeId);

    Optional<Department> findByCodeAndFilialeId(String code, UUID filialeId);

    boolean existsByCodeAndFilialeId(String code, UUID filialeId);

    List<Department> findByFilialeId(UUID filialeId);

    List<Department> findByFilialeIdAndActive(UUID filialeId, boolean active);

    List<Department> findByParentId(UUID parentId, UUID filialeId);

    void delete(UUID id);
}
