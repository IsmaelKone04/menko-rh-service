package com.menko.rh.application.usecase;

import com.menko.rh.domain.model.AuditLog;
import com.menko.rh.domain.port.in.AuditUseCase;
import com.menko.rh.domain.port.out.AuditLogRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditUseCaseImpl implements AuditUseCase {

    private final AuditLogRepositoryPort auditLogRepository;

    @Override
    @Transactional(readOnly = true)
    public AuditLogPage searchLogs(AuditFilter filter, int page, int size) {
        List<AuditLog> logs = auditLogRepository.search(
                filter.actorId(), filter.action(), filter.entityType(),
                filter.filialeId(), filter.from(), filter.to(), page, size);

        long total = auditLogRepository.count(
                filter.actorId(), filter.action(), filter.entityType(),
                filter.filialeId(), filter.from(), filter.to());

        int totalPages = size > 0 ? (int) Math.ceil((double) total / size) : 0;
        return new AuditLogPage(logs, total, totalPages, page, size);
    }
}
