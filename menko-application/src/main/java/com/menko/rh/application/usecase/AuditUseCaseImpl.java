package com.menko.rh.application.usecase;

import com.menko.rh.domain.model.AuditLog;
import com.menko.rh.domain.port.in.AuditUseCase;
import com.menko.rh.domain.port.out.AuditLogRepositoryPort;
import com.menko.rh.domain.valueobject.ReportFormat;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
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

    @Override
    @Transactional(readOnly = true)
    public AuditExportResult exportLogs(AuditFilter filter, ReportFormat format) {
        List<AuditLog> logs = auditLogRepository.findAllForExport(
                filter.actorId(), filter.action(), filter.entityType(),
                filter.filialeId(), filter.from(), filter.to());
        byte[] content = toCsv(logs);
        return new AuditExportResult(content, "audit-logs.csv", "text/csv;charset=UTF-8");
    }

    private byte[] toCsv(List<AuditLog> logs) {
        StringBuilder sb = new StringBuilder();
        sb.append("id,actorId,actorEmail,action,entityType,entityId,filialeId,success,ipAddress,createdAt\n");
        for (AuditLog l : logs) {
            sb.append(l.getId()).append(',')
              .append(l.getActorId()).append(',')
              .append(escape(l.getActorEmail())).append(',')
              .append(escape(l.getAction())).append(',')
              .append(escape(l.getEntityType())).append(',')
              .append(l.getEntityId()).append(',')
              .append(l.getFilialeId()).append(',')
              .append(l.isSuccess()).append(',')
              .append(escape(l.getIpAddress())).append(',')
              .append(l.getCreatedAt()).append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String escape(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }
}
