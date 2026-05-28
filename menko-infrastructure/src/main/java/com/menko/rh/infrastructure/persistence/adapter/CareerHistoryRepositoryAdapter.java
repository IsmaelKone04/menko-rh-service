package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.CareerChangeType;
import com.menko.rh.domain.model.CareerHistory;
import com.menko.rh.domain.port.out.CareerHistoryRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.CareerHistoryJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.CareerHistoryJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CareerHistoryRepositoryAdapter implements CareerHistoryRepositoryPort {

    private final CareerHistoryJpaRepository jpaRepository;

    @Override
    public CareerHistory save(CareerHistory careerHistory) {
        return toDomain(jpaRepository.save(toEntity(careerHistory)));
    }

    @Override
    public Optional<CareerHistory> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<CareerHistory> findByEmployeeId(UUID employeeId) {
        return jpaRepository.findByEmployeeIdOrderByEffectiveDateDescCreatedAtDesc(employeeId)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public List<CareerHistory> findByEmployeeIdAndChangeType(UUID employeeId, CareerChangeType changeType) {
        return jpaRepository.findByEmployeeIdAndChangeType(employeeId, changeType)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<CareerHistory> findLatestByEmployeeId(UUID employeeId) {
        return jpaRepository.findTopByEmployeeIdOrderByEffectiveDateDescCreatedAtDesc(employeeId)
                .map(this::toDomain);
    }

    private CareerHistory toDomain(CareerHistoryJpaEntity e) {
        return CareerHistory.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .changeType(e.getChangeType())
                .effectiveDate(e.getEffectiveDate())
                .filialeFromId(e.getFilialeFromId())
                .departmentFromId(e.getDepartmentFromId())
                .positionFromId(e.getPositionFromId())
                .contractTypeFrom(e.getContractTypeFrom())
                .employmentStatusFrom(e.getEmploymentStatusFrom())
                .salaryFrom(e.getSalaryFrom())
                .filialeToId(e.getFilialeToId())
                .departmentToId(e.getDepartmentToId())
                .positionToId(e.getPositionToId())
                .contractTypeTo(e.getContractTypeTo())
                .employmentStatusTo(e.getEmploymentStatusTo())
                .salaryTo(e.getSalaryTo())
                .notes(e.getNotes())
                .approvedBy(e.getApprovedBy())
                .createdAt(e.getCreatedAt())
                .createdBy(e.getCreatedBy())
                .build();
    }

    private CareerHistoryJpaEntity toEntity(CareerHistory c) {
        return CareerHistoryJpaEntity.builder()
                .id(c.getId())
                .employeeId(c.getEmployeeId())
                .changeType(c.getChangeType())
                .effectiveDate(c.getEffectiveDate())
                .filialeFromId(c.getFilialeFromId())
                .departmentFromId(c.getDepartmentFromId())
                .positionFromId(c.getPositionFromId())
                .contractTypeFrom(c.getContractTypeFrom())
                .employmentStatusFrom(c.getEmploymentStatusFrom())
                .salaryFrom(c.getSalaryFrom())
                .filialeToId(c.getFilialeToId())
                .departmentToId(c.getDepartmentToId())
                .positionToId(c.getPositionToId())
                .contractTypeTo(c.getContractTypeTo())
                .employmentStatusTo(c.getEmploymentStatusTo())
                .salaryTo(c.getSalaryTo())
                .notes(c.getNotes())
                .approvedBy(c.getApprovedBy())
                .createdBy(c.getCreatedBy())
                .build();
    }
}
