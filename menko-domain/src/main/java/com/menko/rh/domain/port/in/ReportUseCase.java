package com.menko.rh.domain.port.in;

import com.menko.rh.domain.valueobject.ReportFormat;

import java.time.LocalDate;
import java.util.UUID;

public interface ReportUseCase {

    ReportResult generatePersonnelRegister(UUID filialeId, ReportFormat format);

    ReportResult generateMonthlyHrReport(UUID filialeId, int year, int month, ReportFormat format);

    ReportResult generateLeaveExport(UUID filialeId, LocalDate from, LocalDate to, ReportFormat format);

    ReportResult generateAttendanceExport(UUID filialeId, LocalDate from, LocalDate to, ReportFormat format);

    ReportResult generateDisciplinaryReport(UUID filialeId, int year, ReportFormat format);

    ReportResult generatePayrollData(UUID filialeId, int year, int month, ReportFormat format);

    record ReportResult(byte[] content, String filename, String contentType) {}
}
