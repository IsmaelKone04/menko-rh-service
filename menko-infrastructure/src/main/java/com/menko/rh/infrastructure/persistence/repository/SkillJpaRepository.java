package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.domain.model.SkillType;
import com.menko.rh.infrastructure.persistence.entity.SkillJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SkillJpaRepository extends JpaRepository<SkillJpaEntity, UUID> {

    Optional<SkillJpaEntity> findByCode(String code);

    boolean existsByCode(String code);

    List<SkillJpaEntity> findByCategoryIdAndActive(UUID categoryId, boolean active);

    List<SkillJpaEntity> findByActive(boolean active);

    @Query("SELECT s FROM SkillJpaEntity s " +
           "JOIN SkillCategoryJpaEntity c ON s.categoryId = c.id " +
           "WHERE (:categoryId IS NULL OR s.categoryId = :categoryId) " +
           "AND (:type IS NULL OR c.type = :type) " +
           "AND (:activeOnly = false OR s.active = true) " +
           "AND (:search IS NULL OR LOWER(s.label) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<SkillJpaEntity> findByFilters(@Param("categoryId") UUID categoryId,
                                       @Param("type") SkillType type,
                                       @Param("activeOnly") boolean activeOnly,
                                       @Param("search") String search,
                                       Pageable pageable);

    @Query("SELECT COUNT(s) FROM SkillJpaEntity s " +
           "JOIN SkillCategoryJpaEntity c ON s.categoryId = c.id " +
           "WHERE (:categoryId IS NULL OR s.categoryId = :categoryId) " +
           "AND (:type IS NULL OR c.type = :type) " +
           "AND (:activeOnly = false OR s.active = true)")
    long countByFilters(@Param("categoryId") UUID categoryId,
                        @Param("type") SkillType type,
                        @Param("activeOnly") boolean activeOnly);
}
