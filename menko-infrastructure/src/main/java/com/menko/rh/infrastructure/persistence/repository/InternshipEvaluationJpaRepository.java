package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.InternshipEvaluationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InternshipEvaluationJpaRepository extends JpaRepository<InternshipEvaluationJpaEntity, UUID> {

    List<InternshipEvaluationJpaEntity> findByInternshipIdOrderByEvaluationDateDesc(UUID internshipId);
}
