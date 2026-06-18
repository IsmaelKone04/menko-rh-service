package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.ContractType;
import com.menko.rh.domain.model.Employee;
import com.menko.rh.domain.model.EmploymentStatus;
import com.menko.rh.domain.port.out.EmployeeRepositoryPort;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.EmployeeJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.EmployeeJpaRepository;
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
public class EmployeeRepositoryAdapter implements EmployeeRepositoryPort {

    private final EmployeeJpaRepository jpaRepository;

    @Override
    public Employee save(Employee employee) {
        return toDomain(jpaRepository.save(toEntity(employee)));
    }

    @Override
    public Optional<Employee> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Employee> findByIdAndFilialeId(UUID id, UUID filialeId) {
        return jpaRepository.findByIdAndFilialeId(id, filialeId).map(this::toDomain);
    }

    @Override
    public Optional<Employee> findByEmployeeNumber(String employeeNumber) {
        return jpaRepository.findByEmployeeNumber(employeeNumber).map(this::toDomain);
    }

    @Override
    public boolean existsByEmployeeNumber(String employeeNumber) {
        return jpaRepository.existsByEmployeeNumber(employeeNumber);
    }

    @Override
    public boolean existsByEmployeeNumberAndFilialeId(String employeeNumber, UUID filialeId) {
        return jpaRepository.existsByEmployeeNumberAndFilialeId(employeeNumber, filialeId);
    }

    @Override
    public PagedResult<Employee> findByFilialeId(UUID filialeId, int page, int size, String sort) {
        return toPagedResult(jpaRepository.findByFilialeId(filialeId, toPageable(page, size, sort)), page, size);
    }

    @Override
    public PagedResult<Employee> findByFilialeIdAndDepartmentId(UUID filialeId, UUID departmentId, int page, int size, String sort) {
        return toPagedResult(jpaRepository.findByFilialeIdAndDepartmentId(filialeId, departmentId, toPageable(page, size, sort)), page, size);
    }

    @Override
    public PagedResult<Employee> findByFilialeIdAndStatus(UUID filialeId, EmploymentStatus status, int page, int size, String sort) {
        return toPagedResult(jpaRepository.findByFilialeIdAndEmploymentStatus(filialeId, status, toPageable(page, size, sort)), page, size);
    }

    @Override
    public PagedResult<Employee> findByFilialeIdAndContractType(UUID filialeId, ContractType contractType, int page, int size, String sort) {
        return toPagedResult(jpaRepository.findByFilialeIdAndContractType(filialeId, contractType, toPageable(page, size, sort)), page, size);
    }

    @Override
    public PagedResult<Employee> search(UUID filialeId, String query, int page, int size, String sort) {
        return toPagedResult(jpaRepository.search(filialeId, query, toPageable(page, size, sort)), page, size);
    }

    @Override
    public List<Employee> findAllByFilialeId(UUID filialeId) {
        return jpaRepository.findByFilialeId(filialeId, Sort.by(Sort.Direction.ASC, "lastName", "firstName"))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public void delete(UUID id) {
        jpaRepository.deleteById(id);
    }

    private PageRequest toPageable(int page, int size, String sort) {
        String[] parts = (sort != null && sort.contains(",")) ? sort.split(",") : new String[]{sort != null ? sort : "lastName", "asc"};
        String field = parts[0].isBlank() ? "lastName" : parts[0];
        Sort.Direction direction = parts.length > 1 && "desc".equalsIgnoreCase(parts[1])
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(page, size, Sort.by(direction, field));
    }

    private PagedResult<Employee> toPagedResult(Page<EmployeeJpaEntity> springPage, int page, int size) {
        return new PagedResult<>(
                springPage.getContent().stream().map(this::toDomain).toList(),
                springPage.getTotalElements(),
                springPage.getTotalPages(),
                page,
                size
        );
    }

    private Employee toDomain(EmployeeJpaEntity e) {
        return Employee.builder()
                .id(e.getId())
                .userId(e.getUserId())
                .filialeId(e.getFilialeId())
                .departmentId(e.getDepartmentId())
                .positionId(e.getPositionId())
                .managerId(e.getManagerId())
                .employeeNumber(e.getEmployeeNumber())
                .firstName(e.getFirstName())
                .lastName(e.getLastName())
                .dateOfBirth(e.getDateOfBirth())
                .gender(e.getGender())
                .nationality(e.getNationality())
                .qualificationLevel(e.getQualificationLevel())
                .nationalId(e.getNationalId())
                .cnpsNumber(e.getCnpsNumber())
                .professionalEmail(e.getProfessionalEmail())
                .personalEmail(e.getPersonalEmail())
                .phonePrimary(e.getPhonePrimary())
                .phoneSecondary(e.getPhoneSecondary())
                .address(e.getAddress())
                .city(e.getCity())
                .country(e.getCountry())
                .hireDate(e.getHireDate())
                .contractType(e.getContractType())
                .contractStartDate(e.getContractStartDate())
                .contractEndDate(e.getContractEndDate())
                .probationEndDate(e.getProbationEndDate())
                .employmentStatus(e.getEmploymentStatus())
                .terminationDate(e.getTerminationDate())
                .terminationReason(e.getTerminationReason())
                .photoUrl(e.getPhotoUrl())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .createdBy(e.getCreatedBy())
                .updatedBy(e.getUpdatedBy())
                .build();
    }

    private EmployeeJpaEntity toEntity(Employee emp) {
        return EmployeeJpaEntity.builder()
                .id(emp.getId())
                .userId(emp.getUserId())
                .filialeId(emp.getFilialeId())
                .departmentId(emp.getDepartmentId())
                .positionId(emp.getPositionId())
                .managerId(emp.getManagerId())
                .employeeNumber(emp.getEmployeeNumber())
                .firstName(emp.getFirstName())
                .lastName(emp.getLastName())
                .dateOfBirth(emp.getDateOfBirth())
                .gender(emp.getGender())
                .nationality(emp.getNationality())
                .qualificationLevel(emp.getQualificationLevel())
                .nationalId(emp.getNationalId())
                .cnpsNumber(emp.getCnpsNumber())
                .professionalEmail(emp.getProfessionalEmail())
                .personalEmail(emp.getPersonalEmail())
                .phonePrimary(emp.getPhonePrimary())
                .phoneSecondary(emp.getPhoneSecondary())
                .address(emp.getAddress())
                .city(emp.getCity())
                .country(emp.getCountry())
                .hireDate(emp.getHireDate())
                .contractType(emp.getContractType())
                .contractStartDate(emp.getContractStartDate())
                .contractEndDate(emp.getContractEndDate())
                .probationEndDate(emp.getProbationEndDate())
                .employmentStatus(emp.getEmploymentStatus())
                .terminationDate(emp.getTerminationDate())
                .terminationReason(emp.getTerminationReason())
                .photoUrl(emp.getPhotoUrl())
                .createdBy(emp.getCreatedBy())
                .updatedBy(emp.getUpdatedBy())
                .build();
    }
}
