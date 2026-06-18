package com.menko.rh.application.usecase;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.DashboardUseCase;
import com.menko.rh.domain.port.out.DashboardQueryPort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class DashboardUseCaseImpl implements DashboardUseCase {

    private final DashboardQueryPort dashboardQueryPort;

    public DashboardUseCaseImpl(DashboardQueryPort dashboardQueryPort) {
        this.dashboardQueryPort = dashboardQueryPort;
    }

    @Override
    public DashboardOverview getOverview(UUID filialeId) {
        long total       = dashboardQueryPort.countTotalEmployees(filialeId);
        long active      = dashboardQueryPort.countEmployeesByStatus(filialeId, "ACTIVE");
        long inactive    = dashboardQueryPort.countEmployeesByStatus(filialeId, "INACTIVE");
        long onLeave     = dashboardQueryPort.countEmployeesByStatus(filialeId, "ON_LEAVE");
        long openJobs    = dashboardQueryPort.countOpenJobPostings(filialeId);
        long pendingLeaves = dashboardQueryPort.countPendingLeaveRequests(filialeId);
        long expiring30  = dashboardQueryPort.countExpiringContracts(filialeId, 30);
        long expiring7   = dashboardQueryPort.countExpiringContracts(filialeId, 7);
        long expiredMed  = dashboardQueryPort.countExpiredMedicalVisits(filialeId);
        long pendingEval     = dashboardQueryPort.countPendingEvaluations(filialeId);
        long totalInternships  = dashboardQueryPort.countTotalInternships(filialeId);
        long activeInternships = dashboardQueryPort.countActiveInternships(filialeId);

        LocalDate now = LocalDate.now();
        double turnoverRate = 0.0;
        double absenteeismRate = 0.0;

        List<TurnoverStat> turnover = dashboardQueryPort.getTurnoverStats(filialeId, now.getYear(), now.getMonthValue());
        if (!turnover.isEmpty()) {
            turnoverRate = turnover.getFirst().turnoverRate();
        }

        List<AbsenteeismStat> absenteeism = dashboardQueryPort.getAbsenteeismStats(filialeId, now.getYear(), now.getMonthValue());
        if (!absenteeism.isEmpty()) {
            absenteeismRate = absenteeism.getFirst().absenteeismRate();
        }

        return new DashboardOverview(
                total, active, inactive, onLeave,
                openJobs, pendingLeaves,
                expiring30, expiring7,
                expiredMed, pendingEval,
                totalInternships, activeInternships,
                turnoverRate, absenteeismRate
        );
    }

    @Override
    public List<HeadcountStat> getHeadcountByDepartment(UUID filialeId) {
        return dashboardQueryPort.getHeadcountByDepartment(filialeId);
    }

    @Override
    public List<TurnoverStat> getTurnover(UUID filialeId, PeriodFilter filter) {
        return dashboardQueryPort.getTurnoverStats(filialeId, filter.year(), filter.month());
    }

    @Override
    public List<AbsenteeismStat> getAbsenteeism(UUID filialeId, PeriodFilter filter) {
        return dashboardQueryPort.getAbsenteeismStats(filialeId, filter.year(), filter.month());
    }

    @Override
    public List<AgePyramidEntry> getAgePyramid(UUID filialeId) {
        return dashboardQueryPort.getAgePyramid(filialeId);
    }

    @Override
    public List<ContractStat> getContractDistribution(UUID filialeId) {
        return dashboardQueryPort.getContractDistribution(filialeId);
    }

    @Override
    public List<GenderStat> getGenderDistribution(UUID filialeId) {
        return dashboardQueryPort.getGenderDistribution(filialeId);
    }

    @Override
    public List<SeniorityStat> getSeniorityDistribution(UUID filialeId) {
        return dashboardQueryPort.getSeniorityDistribution(filialeId);
    }

    @Override
    public List<HRAlert> getAlerts(UUID filialeId) {
        List<HRAlert> alerts = new ArrayList<>();
        LocalDate today = LocalDate.now();

        long expiring7 = dashboardQueryPort.countExpiringContracts(filialeId, 7);
        if (expiring7 > 0) {
            alerts.add(new HRAlert(
                    "EXPIRING_CONTRACT_URGENT", "CRITICAL",
                    expiring7 + " contrat(s) expirant dans les 7 prochains jours",
                    null, "CONTRACT", today.plusDays(7)
            ));
        }

        long expiring30 = dashboardQueryPort.countExpiringContracts(filialeId, 30);
        long between8and30 = expiring30 - expiring7;
        if (between8and30 > 0) {
            alerts.add(new HRAlert(
                    "EXPIRING_CONTRACT", between8and30 > 5 ? "HIGH" : "MEDIUM",
                    between8and30 + " contrat(s) expirant dans les 30 prochains jours",
                    null, "CONTRACT", today.plusDays(30)
            ));
        }

        long expiredMedical = dashboardQueryPort.countExpiredMedicalVisits(filialeId);
        if (expiredMedical > 0) {
            alerts.add(new HRAlert(
                    "EXPIRED_MEDICAL_VISIT", "HIGH",
                    expiredMedical + " visite(s) médicale(s) expirée(s)",
                    null, "MEDICAL_VISIT", today
            ));
        }

        long pendingLeaves = dashboardQueryPort.countPendingLeaveRequests(filialeId);
        if (pendingLeaves > 10) {
            alerts.add(new HRAlert(
                    "PENDING_LEAVE_REQUESTS", "MEDIUM",
                    pendingLeaves + " demande(s) de congé en attente de traitement",
                    null, "LEAVE_REQUEST", today
            ));
        }

        long pendingEvals = dashboardQueryPort.countPendingEvaluations(filialeId);
        if (pendingEvals > 0) {
            alerts.add(new HRAlert(
                    "PENDING_EVALUATIONS", "LOW",
                    pendingEvals + " évaluation(s) en attente",
                    null, "EVALUATION", today
            ));
        }

        return alerts;
    }
}
