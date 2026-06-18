package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.out.DashboardQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DashboardQueryPortAdapter implements DashboardQueryPort {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public long countTotalEmployees(UUID filialeId) {
        Long result = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM employees WHERE filiale_id = ?",
                Long.class, filialeId);
        return result != null ? result : 0L;
    }

    @Override
    public long countEmployeesByStatus(UUID filialeId, String status) {
        Long result = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM employees WHERE filiale_id = ? AND employment_status = ?",
                Long.class, filialeId, status);
        return result != null ? result : 0L;
    }

    @Override
    public long countOpenJobPostings(UUID filialeId) {
        Long result = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM job_postings WHERE filiale_id = ? AND status = 'PUBLISHED'",
                Long.class, filialeId);
        return result != null ? result : 0L;
    }

    @Override
    public long countPendingLeaveRequests(UUID filialeId) {
        Long result = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM leave_requests " +
                "WHERE filiale_id = ? AND status IN ('PENDING', 'MANAGER_APPROVED')",
                Long.class, filialeId);
        return result != null ? result : 0L;
    }

    @Override
    public long countExpiringContracts(UUID filialeId, int daysAhead) {
        Long result = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM employees " +
                "WHERE filiale_id = ? " +
                "AND contract_end_date IS NOT NULL " +
                "AND contract_end_date BETWEEN CURRENT_DATE AND CURRENT_DATE + ? " +
                "AND employment_status IN ('ACTIVE', 'PROBATION')",
                Long.class, filialeId, daysAhead);
        return result != null ? result : 0L;
    }

    @Override
    public long countExpiredMedicalVisits(UUID filialeId) {
        Long result = jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT mv.employee_id) " +
                "FROM medical_visits mv " +
                "JOIN employees e ON e.id = mv.employee_id " +
                "WHERE mv.filiale_id = ? " +
                "AND mv.next_visit_date < CURRENT_DATE " +
                "AND e.employment_status IN ('ACTIVE', 'PROBATION')",
                Long.class, filialeId);
        return result != null ? result : 0L;
    }

    @Override
    public long countPendingEvaluations(UUID filialeId) {
        Long result = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM evaluations WHERE filiale_id = ? AND status != 'COMPLETED'",
                Long.class, filialeId);
        return result != null ? result : 0L;
    }

    @Override
    public long countTotalInternships(UUID filialeId) {
        Long result = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM internship_agreements WHERE filiale_id = ?",
                Long.class, filialeId);
        return result != null ? result : 0L;
    }

    @Override
    public long countActiveInternships(UUID filialeId) {
        Long result = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM internship_agreements WHERE filiale_id = ? AND status = 'ACTIVE'",
                Long.class, filialeId);
        return result != null ? result : 0L;
    }

    @Override
    public List<HeadcountStat> getHeadcountByDepartment(UUID filialeId) {
        return jdbcTemplate.query(
                "SELECT e.department_id, d.nom AS department_name, " +
                "COUNT(*) AS total, " +
                "SUM(CASE WHEN e.employment_status = 'ACTIVE' THEN 1 ELSE 0 END) AS active_count " +
                "FROM employees e " +
                "LEFT JOIN departments d ON d.id = e.department_id " +
                "WHERE e.filiale_id = ? " +
                "GROUP BY e.department_id, d.nom " +
                "ORDER BY total DESC",
                (rs, rowNum) -> new HeadcountStat(
                        rs.getObject("department_id", UUID.class),
                        rs.getString("department_name"),
                        rs.getLong("total"),
                        rs.getLong("active_count")
                ),
                filialeId);
    }

    @Override
    public List<TurnoverStat> getTurnoverStats(UUID filialeId, int year, Integer month) {
        long avgHeadcount = countNonTerminated(filialeId);

        if (month != null) {
            Long dep = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM employees " +
                    "WHERE filiale_id = ? AND termination_date IS NOT NULL " +
                    "AND EXTRACT(YEAR FROM termination_date) = ? " +
                    "AND EXTRACT(MONTH FROM termination_date) = ?",
                    Long.class, filialeId, year, month);
            Long arr = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM employees " +
                    "WHERE filiale_id = ? AND EXTRACT(YEAR FROM hire_date) = ? " +
                    "AND EXTRACT(MONTH FROM hire_date) = ?",
                    Long.class, filialeId, year, month);
            long departures = dep != null ? dep : 0L;
            long arrivals = arr != null ? arr : 0L;
            double rate = avgHeadcount > 0 ? (departures * 100.0 / avgHeadcount) : 0.0;
            return List.of(new TurnoverStat(year, month, departures, arrivals, avgHeadcount, rate));
        }

        return jdbcTemplate.query(
                "SELECT s.mo, " +
                "  COALESCE(dep.cnt, 0) AS departures, " +
                "  COALESCE(arr.cnt, 0) AS arrivals " +
                "FROM generate_series(1, 12) AS s(mo) " +
                "LEFT JOIN (" +
                "  SELECT EXTRACT(MONTH FROM termination_date)::int AS mo, COUNT(*) AS cnt " +
                "  FROM employees WHERE filiale_id = ? AND termination_date IS NOT NULL " +
                "  AND EXTRACT(YEAR FROM termination_date) = ? GROUP BY mo" +
                ") dep ON dep.mo = s.mo " +
                "LEFT JOIN (" +
                "  SELECT EXTRACT(MONTH FROM hire_date)::int AS mo, COUNT(*) AS cnt " +
                "  FROM employees WHERE filiale_id = ? AND EXTRACT(YEAR FROM hire_date) = ? " +
                "  GROUP BY mo" +
                ") arr ON arr.mo = s.mo " +
                "ORDER BY s.mo",
                (rs, rowNum) -> {
                    long d = rs.getLong("departures");
                    long a = rs.getLong("arrivals");
                    double rate = avgHeadcount > 0 ? (d * 100.0 / avgHeadcount) : 0.0;
                    return new TurnoverStat(year, rs.getInt("mo"), d, a, avgHeadcount, rate);
                },
                filialeId, year, filialeId, year);
    }

    @Override
    public List<AbsenteeismStat> getAbsenteeismStats(UUID filialeId, int year, Integer month) {
        long employeeCount = countNonTerminated(filialeId);

        if (month != null) {
            Long raw = jdbcTemplate.queryForObject(
                    "SELECT COALESCE(CAST(SUM(days_count) AS BIGINT), 0) FROM leave_requests " +
                    "WHERE filiale_id = ? AND status = 'APPROVED' " +
                    "AND EXTRACT(YEAR FROM start_date) = ? AND EXTRACT(MONTH FROM start_date) = ?",
                    Long.class, filialeId, year, month);
            long absentDays = raw != null ? raw : 0L;
            long totalDays = employeeCount * 22;
            double rate = totalDays > 0 ? (absentDays * 100.0 / totalDays) : 0.0;
            return List.of(new AbsenteeismStat(year, month, totalDays, absentDays, rate));
        }

        return jdbcTemplate.query(
                "SELECT s.mo, COALESCE(CAST(SUM(lr.days_count) AS BIGINT), 0) AS absent_days " +
                "FROM generate_series(1, 12) AS s(mo) " +
                "LEFT JOIN leave_requests lr ON " +
                "  lr.filiale_id = ? " +
                "  AND lr.status = 'APPROVED' " +
                "  AND EXTRACT(YEAR FROM lr.start_date) = ? " +
                "  AND EXTRACT(MONTH FROM lr.start_date) = s.mo " +
                "GROUP BY s.mo " +
                "ORDER BY s.mo",
                (rs, rowNum) -> {
                    long absentDays = rs.getLong("absent_days");
                    long totalDays = employeeCount * 22;
                    double rate = totalDays > 0 ? (absentDays * 100.0 / totalDays) : 0.0;
                    return new AbsenteeismStat(year, rs.getInt("mo"), totalDays, absentDays, rate);
                },
                filialeId, year);
    }

    @Override
    public List<AgePyramidEntry> getAgePyramid(UUID filialeId) {
        return jdbcTemplate.query(
                "SELECT " +
                "  CASE " +
                "    WHEN EXTRACT(YEAR FROM AGE(date_of_birth)) < 25 THEN '< 25 ans' " +
                "    WHEN EXTRACT(YEAR FROM AGE(date_of_birth)) < 35 THEN '25-34 ans' " +
                "    WHEN EXTRACT(YEAR FROM AGE(date_of_birth)) < 45 THEN '35-44 ans' " +
                "    WHEN EXTRACT(YEAR FROM AGE(date_of_birth)) < 55 THEN '45-54 ans' " +
                "    ELSE '55+ ans' " +
                "  END AS age_range, " +
                "  SUM(CASE WHEN gender = 'MALE' THEN 1 ELSE 0 END) AS male_count, " +
                "  SUM(CASE WHEN gender = 'FEMALE' THEN 1 ELSE 0 END) AS female_count, " +
                "  COUNT(*) AS total " +
                "FROM employees " +
                "WHERE filiale_id = ? AND employment_status NOT IN ('RESIGNED', 'TERMINATED') " +
                "AND date_of_birth IS NOT NULL " +
                "GROUP BY age_range " +
                "ORDER BY age_range",
                (rs, rowNum) -> new AgePyramidEntry(
                        rs.getString("age_range"),
                        rs.getLong("male_count"),
                        rs.getLong("female_count"),
                        rs.getLong("total")
                ),
                filialeId);
    }

    @Override
    public List<ContractStat> getContractDistribution(UUID filialeId) {
        return jdbcTemplate.query(
                "SELECT contract_type, COUNT(*) AS cnt, " +
                "  COUNT(*) * 100.0 / SUM(COUNT(*)) OVER () AS pct " +
                "FROM employees " +
                "WHERE filiale_id = ? AND employment_status NOT IN ('RESIGNED', 'TERMINATED') " +
                "GROUP BY contract_type " +
                "ORDER BY cnt DESC",
                (rs, rowNum) -> new ContractStat(
                        rs.getString("contract_type"),
                        rs.getLong("cnt"),
                        rs.getDouble("pct")
                ),
                filialeId);
    }

    @Override
    public List<GenderStat> getGenderDistribution(UUID filialeId) {
        return jdbcTemplate.query(
                "SELECT gender::text AS gender, COUNT(*) AS cnt, " +
                "  COUNT(*) * 100.0 / SUM(COUNT(*)) OVER () AS pct " +
                "FROM employees " +
                "WHERE filiale_id = ? AND employment_status NOT IN ('RESIGNED', 'TERMINATED') " +
                "GROUP BY gender " +
                "ORDER BY cnt DESC",
                (rs, rowNum) -> new GenderStat(
                        rs.getString("gender"),
                        rs.getLong("cnt"),
                        rs.getDouble("pct")
                ),
                filialeId);
    }

    @Override
    public List<SeniorityStat> getSeniorityDistribution(UUID filialeId) {
        return jdbcTemplate.query(
                "SELECT " +
                "  CASE " +
                "    WHEN hire_date >= CURRENT_DATE - INTERVAL '1 year'  THEN '0-1 an' " +
                "    WHEN hire_date >= CURRENT_DATE - INTERVAL '3 years' THEN '1-3 ans' " +
                "    WHEN hire_date >= CURRENT_DATE - INTERVAL '5 years' THEN '3-5 ans' " +
                "    WHEN hire_date >= CURRENT_DATE - INTERVAL '10 years' THEN '5-10 ans' " +
                "    ELSE '10+ ans' " +
                "  END AS seniority_range, " +
                "  COUNT(*) AS cnt, " +
                "  COUNT(*) * 100.0 / SUM(COUNT(*)) OVER () AS pct " +
                "FROM employees " +
                "WHERE filiale_id = ? AND employment_status NOT IN ('RESIGNED', 'TERMINATED') " +
                "GROUP BY seniority_range " +
                "ORDER BY MIN(hire_date)",
                (rs, rowNum) -> new SeniorityStat(
                        rs.getString("seniority_range"),
                        rs.getLong("cnt"),
                        rs.getDouble("pct")
                ),
                filialeId);
    }

    private long countNonTerminated(UUID filialeId) {
        Long result = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM employees " +
                "WHERE filiale_id = ? AND employment_status NOT IN ('RESIGNED', 'TERMINATED')",
                Long.class, filialeId);
        return result != null ? result : 0L;
    }
}
