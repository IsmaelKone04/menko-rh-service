package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.AuditLog;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AuditLogRepositoryPort {

    AuditLog save(AuditLog auditLog);

    List<AuditLog> search(UUID actorId, String action, String entityType,
                          UUID filialeId, LocalDateTime from, LocalDateTime to,
                          int page, int size);

    long count(UUID actorId, String action, String entityType,
               UUID filialeId, LocalDateTime from, LocalDateTime to);

    List<AuditLog> findAllForExport(UUID actorId, String action, String entityType,
                                    UUID filialeId, LocalDateTime from, LocalDateTime to);
}
