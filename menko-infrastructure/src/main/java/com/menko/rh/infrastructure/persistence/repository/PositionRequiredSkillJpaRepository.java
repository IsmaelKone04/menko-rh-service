package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.PositionRequiredSkillJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PositionRequiredSkillJpaRepository
        extends JpaRepository<PositionRequiredSkillJpaEntity, PositionRequiredSkillJpaEntity.PositionSkillId> {

    List<PositionRequiredSkillJpaEntity> findByIdPositionId(UUID positionId);

    @Modifying
    @Query("DELETE FROM PositionRequiredSkillJpaEntity p WHERE p.id.positionId = :positionId")
    void deleteByPositionId(@Param("positionId") UUID positionId);
}
