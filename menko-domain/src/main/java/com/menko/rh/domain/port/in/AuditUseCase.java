package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.AuditLog;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AuditUseCase {

    record AuditLogPage(List<AuditLog> content, long totalElements, int totalPages, int page, int size) {}

    record AuditFilter(
            UUID actorId,
            String action,
            String entityType,
            UUID filialeId,
            LocalDateTime from,
            LocalDateTime to
    ) {}

    AuditLogPage searchLogs(AuditFilter filter, int page, int size);
}
