package com.menko.rh.domain.port.out;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ReportDataPort {

    List<Map<String, Object>> getPersonnelRegisterData(UUID filialeId);

    List<Map<String, Object>> getMonthlyHrData(UUID filialeId, int year, int month);

    List<Map<String, Object>> getLeaveData(UUID filialeId, LocalDate from, LocalDate to);

    List<Map<String, Object>> getAttendanceData(UUID filialeId, LocalDate from, LocalDate to);

    List<Map<String, Object>> getDisciplinaryData(UUID filialeId, int year);

    List<Map<String, Object>> getPayrollData(UUID filialeId, int year, int month);
}
