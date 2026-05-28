package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.EmergencyContact;
import com.menko.rh.domain.port.out.EmergencyContactRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.EmergencyContactJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.EmergencyContactJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EmergencyContactRepositoryAdapter implements EmergencyContactRepositoryPort {

    private final EmergencyContactJpaRepository jpaRepository;

    @Override
    public EmergencyContact save(EmergencyContact contact) {
        return toDomain(jpaRepository.save(toEntity(contact)));
    }

    @Override
    public Optional<EmergencyContact> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<EmergencyContact> findByIdAndEmployeeId(UUID id, UUID employeeId) {
        return jpaRepository.findByIdAndEmployeeId(id, employeeId).map(this::toDomain);
    }

    @Override
    public List<EmergencyContact> findByEmployeeId(UUID employeeId) {
        return jpaRepository.findByEmployeeId(employeeId).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<EmergencyContact> findPrimaryByEmployeeId(UUID employeeId) {
        return jpaRepository.findByEmployeeIdAndPrimaryTrue(employeeId).map(this::toDomain);
    }

    @Override
    @Transactional
    public void clearPrimaryForEmployee(UUID employeeId) {
        jpaRepository.clearPrimaryForEmployee(employeeId);
    }

    @Override
    public void delete(UUID id) {
        jpaRepository.deleteById(id);
    }

    private EmergencyContact toDomain(EmergencyContactJpaEntity e) {
        return EmergencyContact.builder()
                .id(e.getId())
                .employeeId(e.getEmployeeId())
                .name(e.getName())
                .relationship(e.getRelationship())
                .phonePrimary(e.getPhonePrimary())
                .phoneSecondary(e.getPhoneSecondary())
                .email(e.getEmail())
                .primary(e.isPrimary())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    private EmergencyContactJpaEntity toEntity(EmergencyContact c) {
        return EmergencyContactJpaEntity.builder()
                .id(c.getId())
                .employeeId(c.getEmployeeId())
                .name(c.getName())
                .relationship(c.getRelationship())
                .phonePrimary(c.getPhonePrimary())
                .phoneSecondary(c.getPhoneSecondary())
                .email(c.getEmail())
                .primary(c.isPrimary())
                .build();
    }
}
