package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.AuditLog;
import com.menko.rh.domain.port.out.AuditLogRepositoryPort;
import com.menko.rh.infrastructure.persistence.entity.AuditLogJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.AuditLogJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AuditLogRepositoryAdapter implements AuditLogRepositoryPort {

    private final AuditLogJpaRepository jpaRepository;

    @Override
    public AuditLog save(AuditLog log) {
        return toDomain(jpaRepository.save(toEntity(log)));
    }

    @Override
    public List<AuditLog> search(UUID actorId, String action, String entityType,
                                  UUID filialeId, LocalDateTime from, LocalDateTime to,
                                  int page, int size) {
        return jpaRepository.search(actorId, action, entityType, filialeId, from, to,
                PageRequest.of(page, size))
                .stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public long count(UUID actorId, String action, String entityType,
                      UUID filialeId, LocalDateTime from, LocalDateTime to) {
        return jpaRepository.search(actorId, action, entityType, filialeId, from, to,
                PageRequest.of(0, Integer.MAX_VALUE)).getTotalElements();
    }

    @Override
    public List<AuditLog> findAllForExport(UUID actorId, String action, String entityType,
                                           UUID filialeId, LocalDateTime from, LocalDateTime to) {
        return jpaRepository.search(actorId, action, entityType, filialeId, from, to,
                org.springframework.data.domain.Pageable.unpaged())
                .stream().map(this::toDomain).collect(Collectors.toList());
    }

    private AuditLog toDomain(AuditLogJpaEntity e) {
        return AuditLog.builder()
                .id(e.getId())
                .actorId(e.getActorId())
                .actorEmail(e.getActorEmail())
                .action(e.getAction())
                .entityType(e.getEntityType())
                .entityId(e.getEntityId())
                .oldValue(e.getOldValue())
                .newValue(e.getNewValue())
                .ipAddress(e.getIpAddress())
                .userAgent(e.getUserAgent())
                .filialeId(e.getFilialeId())
                .success(e.isSuccess())
                .errorMessage(e.getErrorMessage())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private AuditLogJpaEntity toEntity(AuditLog l) {
        return AuditLogJpaEntity.builder()
                .id(l.getId())
                .actorId(l.getActorId())
                .actorEmail(l.getActorEmail())
                .action(l.getAction())
                .entityType(l.getEntityType())
                .entityId(l.getEntityId())
                .oldValue(l.getOldValue())
                .newValue(l.getNewValue())
                .ipAddress(l.getIpAddress())
                .userAgent(l.getUserAgent())
                .filialeId(l.getFilialeId())
                .success(l.isSuccess())
                .errorMessage(l.getErrorMessage())
                .build();
    }
}
