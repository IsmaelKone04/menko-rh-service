package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.*;

import java.util.List;
import java.util.UUID;

public interface DashboardQueryPort {

    long countTotalEmployees(UUID filialeId);

    long countEmployeesByStatus(UUID filialeId, String status);

    long countOpenJobPostings(UUID filialeId);

    long countPendingLeaveRequests(UUID filialeId);

    long countExpiringContracts(UUID filialeId, int daysAhead);

    long countExpiredMedicalVisits(UUID filialeId);

    long countPendingEvaluations(UUID filialeId);

    long countTotalInternships(UUID filialeId);

    long countActiveInternships(UUID filialeId);

    List<HeadcountStat> getHeadcountByDepartment(UUID filialeId);

    List<TurnoverStat> getTurnoverStats(UUID filialeId, int year, Integer month);

    List<AbsenteeismStat> getAbsenteeismStats(UUID filialeId, int year, Integer month);

    List<AgePyramidEntry> getAgePyramid(UUID filialeId);

    List<ContractStat> getContractDistribution(UUID filialeId);

    List<GenderStat> getGenderDistribution(UUID filialeId);

    List<SeniorityStat> getSeniorityDistribution(UUID filialeId);
}
