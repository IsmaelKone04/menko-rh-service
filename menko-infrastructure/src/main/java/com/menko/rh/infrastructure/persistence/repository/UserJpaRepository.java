package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.UserJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserJpaRepository extends JpaRepository<UserJpaEntity, UUID> {

    Optional<UserJpaEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("""
            SELECT u FROM UserJpaEntity u
            WHERE u.filialeId = :filialeId
            AND (:search IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))
                 OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%'))
                 OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<UserJpaEntity> findByFilialeIdAndSearch(
            @Param("filialeId") UUID filialeId,
            @Param("search") String search,
            Pageable pageable);

    @Query("""
            SELECT u FROM UserJpaEntity u
            WHERE :search IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))
                 OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%'))
                 OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%'))
            """)
    Page<UserJpaEntity> findAllWithSearch(@Param("search") String search, Pageable pageable);
}
