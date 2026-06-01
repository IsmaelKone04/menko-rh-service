package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.InterviewJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InterviewJpaRepository extends JpaRepository<InterviewJpaEntity, UUID> {

    Optional<InterviewJpaEntity> findByIdAndFilialeId(UUID id, UUID filialeId);
    List<InterviewJpaEntity> findByCandidateIdAndFilialeIdOrderByScheduledAtDesc(UUID candidateId, UUID filialeId);
}
