package com.menko.rh.infrastructure.persistence.repository;

import com.menko.rh.infrastructure.persistence.entity.UserRoleJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface UserRoleJpaRepository extends JpaRepository<UserRoleJpaEntity, UUID> {

    @Query("SELECT ur FROM UserRoleJpaEntity ur JOIN FETCH ur.role r LEFT JOIN FETCH r.permissions WHERE ur.user.id = :userId")
    List<UserRoleJpaEntity> findByUserIdWithRole(@Param("userId") UUID userId);

    @Modifying
    @Query("DELETE FROM UserRoleJpaEntity ur WHERE ur.user.id = :userId AND ur.role.id = :roleId")
    void deleteByUserIdAndRoleId(@Param("userId") UUID userId, @Param("roleId") UUID roleId);
}
