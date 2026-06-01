package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.ContractType;
import com.menko.rh.domain.model.Employee;
import com.menko.rh.domain.model.EmploymentStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepositoryPort {

    Employee save(Employee employee);

    Optional<Employee> findById(UUID id);

    Optional<Employee> findByIdAndFilialeId(UUID id, UUID filialeId);

    Optional<Employee> findByEmployeeNumber(String employeeNumber);

    boolean existsByEmployeeNumber(String employeeNumber);

    boolean existsByEmployeeNumberAndFilialeId(String employeeNumber, UUID filialeId);

    PagedResult<Employee> findByFilialeId(UUID filialeId, int page, int size, String sort);

    PagedResult<Employee> findByFilialeIdAndDepartmentId(UUID filialeId, UUID departmentId, int page, int size, String sort);

    PagedResult<Employee> findByFilialeIdAndStatus(UUID filialeId, EmploymentStatus status, int page, int size, String sort);

    PagedResult<Employee> findByFilialeIdAndContractType(UUID filialeId, ContractType contractType, int page, int size, String sort);

    PagedResult<Employee> search(UUID filialeId, String query, int page, int size, String sort);

    List<Employee> findAllByFilialeId(UUID filialeId);

    void delete(UUID id);
}
