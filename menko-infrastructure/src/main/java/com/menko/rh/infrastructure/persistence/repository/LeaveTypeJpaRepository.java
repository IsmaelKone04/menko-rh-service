package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.LeaveTypeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LeaveTypeJpaRepository extends JpaRepository<LeaveTypeJpaEntity, UUID> {

    Optional<LeaveTypeJpaEntity> findByCode(String code);

    boolean existsByCode(String code);

    List<LeaveTypeJpaEntity> findByActive(boolean active);
}
