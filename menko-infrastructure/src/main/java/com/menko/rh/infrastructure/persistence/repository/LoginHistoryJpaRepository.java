package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.LoginHistoryJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LoginHistoryJpaRepository extends JpaRepository<LoginHistoryJpaEntity, UUID> {

    Page<LoginHistoryJpaEntity> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
}
