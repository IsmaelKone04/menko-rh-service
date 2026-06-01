package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.port.out.ReportDataPort;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ReportDataPortAdapter implements ReportDataPort {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public List<Map<String, Object>> getPersonnelRegisterData(UUID filialeId) {
        return jdbcTemplate.queryForList(
                "SELECT " +
                "  e.employee_number   AS matricule, " +
                "  e.last_name         AS nom, " +
                "  e.first_name        AS prenom, " +
                "  e.gender::text      AS genre, " +
                "  e.date_of_birth     AS date_naissance, " +
                "  f.nom               AS filiale, " +
                "  d.nom               AS departement, " +
                "  p.title             AS poste, " +
                "  e.contract_type     AS type_contrat, " +
                "  e.hire_date         AS date_embauche, " +
                "  e.employment_status AS statut, " +
                "  e.cnps_number       AS cnps " +
                "FROM employees e " +
                "LEFT JOIN filiales f   ON f.id = e.filiale_id " +
                "LEFT JOIN departments d ON d.id = e.department_id " +
                "LEFT JOIN positions p  ON p.id = e.position_id " +
                "WHERE e.filiale_id = ? " +
                "ORDER BY e.last_name, e.first_name",
                filialeId);
    }

    @Override
    public List<Map<String, Object>> getMonthlyHrData(UUID filialeId, int year, int month) {
        return jdbcTemplate.queryForList(
                "SELECT " +
                "  e.employee_number          AS matricule, " +
                "  e.last_name                AS nom, " +
                "  e.first_name               AS prenom, " +
                "  d.nom                      AS departement, " +
                "  p.title                    AS poste, " +
                "  e.contract_type            AS type_contrat, " +
                "  e.employment_status        AS statut, " +
                "  COALESCE(lb.solde, 0)      AS solde_conges, " +
                "  COALESCE(ts.presences, 0)  AS jours_presences, " +
                "  COALESCE(ts.absences, 0)   AS jours_absences " +
                "FROM employees e " +
                "LEFT JOIN departments d ON d.id = e.department_id " +
                "LEFT JOIN positions p   ON p.id = e.position_id " +
                "LEFT JOIN (" +
                "  SELECT employee_id, " +
                "    CAST(SUM(total_days - used_days - pending_days) AS DECIMAL(10,1)) AS solde " +
                "  FROM leave_balances WHERE year = ? " +
                "  GROUP BY employee_id" +
                ") lb ON lb.employee_id = e.id " +
                "LEFT JOIN (" +
                "  SELECT employee_id, " +
                "    SUM(CASE WHEN status IN ('PRESENT','LATE','HALF_DAY','REMOTE') THEN 1 ELSE 0 END) AS presences, " +
                "    SUM(CASE WHEN status = 'ABSENT' THEN 1 ELSE 0 END) AS absences " +
                "  FROM timesheets " +
                "  WHERE EXTRACT(YEAR FROM date) = ? AND EXTRACT(MONTH FROM date) = ? " +
                "  GROUP BY employee_id" +
                ") ts ON ts.employee_id = e.id " +
                "WHERE e.filiale_id = ? " +
                "ORDER BY e.last_name, e.first_name",
                year, year, month, filialeId);
    }

    @Override
    public List<Map<String, Object>> getLeaveData(UUID filialeId, LocalDate from, LocalDate to) {
        return jdbcTemplate.queryForList(
                "SELECT " +
                "  (e.last_name || ' ' || e.first_name) AS employe, " +
                "  e.employee_number AS matricule, " +
                "  lt.label          AS type_conge, " +
                "  lr.start_date     AS date_debut, " +
                "  lr.end_date       AS date_fin, " +
                "  lr.days_count     AS duree_jours, " +
                "  lr.status         AS statut, " +
                "  lr.reason         AS commentaire " +
                "FROM leave_requests lr " +
                "JOIN employees   e  ON e.id  = lr.employee_id " +
                "JOIN leave_types lt ON lt.id = lr.leave_type_id " +
                "WHERE lr.filiale_id = ? " +
                "AND lr.start_date >= ? AND lr.start_date <= ? " +
                "ORDER BY lr.start_date, e.last_name",
                filialeId, from, to);
    }

    @Override
    public List<Map<String, Object>> getAttendanceData(UUID filialeId, LocalDate from, LocalDate to) {
        return jdbcTemplate.queryForList(
                "SELECT " +
                "  (e.last_name || ' ' || e.first_name) AS employe, " +
                "  e.employee_number   AS matricule, " +
                "  ts.date             AS date, " +
                "  ts.check_in         AS heure_arrivee, " +
                "  ts.check_out        AS heure_depart, " +
                "  ts.late_minutes     AS retard_minutes, " +
                "  ts.overtime_minutes AS heures_supplementaires " +
                "FROM timesheets ts " +
                "JOIN employees e ON e.id = ts.employee_id " +
                "WHERE ts.filiale_id = ? " +
                "AND ts.date >= ? AND ts.date <= ? " +
                "ORDER BY ts.date, e.last_name",
                filialeId, from, to);
    }

    @Override
    public List<Map<String, Object>> getDisciplinaryData(UUID filialeId, int year) {
        return jdbcTemplate.queryForList(
                "SELECT " +
                "  (e.last_name || ' ' || e.first_name) AS employe, " +
                "  e.employee_number AS matricule, " +
                "  dt.name           AS type_sanction, " +
                "  dr.incident_date  AS date_sanction, " +
                "  dr.status         AS statut, " +
                "  dr.description    AS description " +
                "FROM disciplinary_records dr " +
                "JOIN employees         e  ON e.id  = dr.employee_id " +
                "JOIN disciplinary_types dt ON dt.id = dr.type_id " +
                "WHERE dr.filiale_id = ? " +
                "AND EXTRACT(YEAR FROM dr.incident_date) = ? " +
                "ORDER BY dr.incident_date, e.last_name",
                filialeId, year);
    }

    @Override
    public List<Map<String, Object>> getPayrollData(UUID filialeId, int year, int month) {
        // Module paie non encore implémenté — retourne la structure employés avec montants à zéro
        return jdbcTemplate.queryForList(
                "SELECT " +
                "  e.employee_number AS matricule, " +
                "  e.last_name       AS nom, " +
                "  e.first_name      AS prenom, " +
                "  d.nom             AS departement, " +
                "  p.title           AS poste, " +
                "  0                 AS salaire_base, " +
                "  0                 AS primes, " +
                "  0                 AS retenues, " +
                "  0                 AS net_a_payer " +
                "FROM employees e " +
                "LEFT JOIN departments d ON d.id = e.department_id " +
                "LEFT JOIN positions p   ON p.id = e.position_id " +
                "WHERE e.filiale_id = ? AND e.employment_status = 'ACTIVE' " +
                "ORDER BY e.last_name, e.first_name",
                filialeId);
    }
}
