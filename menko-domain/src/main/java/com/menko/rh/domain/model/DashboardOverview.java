package com.menko.rh.domain.model;

public record DashboardOverview(
        long totalEmployees,
        long activeEmployees,
        long inactiveEmployees,
        long onLeaveEmployees,
        long openJobPostings,
        long pendingLeaveRequests,
        long expiringContractsNext30Days,
        long expiringContractsNext7Days,
        long expiredMedicalVisits,
        long pendingEvaluations,
        long totalInternships,
        long activeInternships,
        double monthlyTurnoverRate,
        double absenteeismRate
) {}
