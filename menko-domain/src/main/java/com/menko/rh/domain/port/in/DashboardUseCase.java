package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.*;

import java.util.List;
import java.util.UUID;

public interface DashboardUseCase {

    DashboardOverview getOverview(UUID filialeId);

    List<HeadcountStat> getHeadcountByDepartment(UUID filialeId);

    List<TurnoverStat> getTurnover(UUID filialeId, PeriodFilter filter);

    List<AbsenteeismStat> getAbsenteeism(UUID filialeId, PeriodFilter filter);

    List<AgePyramidEntry> getAgePyramid(UUID filialeId);

    List<ContractStat> getContractDistribution(UUID filialeId);

    List<GenderStat> getGenderDistribution(UUID filialeId);

    List<SeniorityStat> getSeniorityDistribution(UUID filialeId);

    List<HRAlert> getAlerts(UUID filialeId);

    record PeriodFilter(int year, Integer month) {}
}
