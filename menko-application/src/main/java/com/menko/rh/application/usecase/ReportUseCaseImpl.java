package com.menko.rh.application.usecase;

import com.menko.rh.application.service.ReportRenderer;
import com.menko.rh.domain.port.in.ReportUseCase;
import com.menko.rh.domain.port.out.ReportDataPort;
import com.menko.rh.domain.valueobject.ReportFormat;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ReportUseCaseImpl implements ReportUseCase {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private static final List<String> PERSONNEL_HEADERS = List.of(
            "matricule", "nom", "prenom", "genre", "date_naissance",
            "filiale", "departement", "poste", "type_contrat",
            "date_embauche", "statut", "cnps"
    );
    private static final List<String> MONTHLY_HR_HEADERS = List.of(
            "matricule", "nom", "prenom", "departement", "poste",
            "type_contrat", "statut", "solde_conges", "jours_presences", "jours_absences"
    );
    private static final List<String> LEAVE_HEADERS = List.of(
            "employe", "matricule", "type_conge", "date_debut",
            "date_fin", "duree_jours", "statut", "commentaire"
    );
    private static final List<String> ATTENDANCE_HEADERS = List.of(
            "employe", "matricule", "date", "heure_arrivee",
            "heure_depart", "retard_minutes", "heures_supplementaires"
    );
    private static final List<String> DISCIPLINARY_HEADERS = List.of(
            "employe", "matricule", "type_sanction", "date_sanction", "statut", "description"
    );
    private static final List<String> PAYROLL_HEADERS = List.of(
            "matricule", "nom", "prenom", "departement", "poste",
            "salaire_base", "primes", "retenues", "net_a_payer"
    );

    private final ReportDataPort reportDataPort;
    private final ReportRenderer reportRenderer;

    public ReportUseCaseImpl(ReportDataPort reportDataPort, ReportRenderer reportRenderer) {
        this.reportDataPort = reportDataPort;
        this.reportRenderer = reportRenderer;
    }

    @Override
    public ReportResult generatePersonnelRegister(UUID filialeId, ReportFormat format) {
        List<Map<String, Object>> data = reportDataPort.getPersonnelRegisterData(filialeId);
        return render("Registre du Personnel", PERSONNEL_HEADERS, data, format,
                "registre_personnel_" + LocalDate.now().format(DATE_FMT));
    }

    @Override
    public ReportResult generateMonthlyHrReport(UUID filialeId, int year, int month, ReportFormat format) {
        List<Map<String, Object>> data = reportDataPort.getMonthlyHrData(filialeId, year, month);
        return render("Rapport RH Mensuel", MONTHLY_HR_HEADERS, data, format,
                "rapport_rh_" + year + String.format("%02d", month));
    }

    @Override
    public ReportResult generateLeaveExport(UUID filialeId, LocalDate from, LocalDate to, ReportFormat format) {
        List<Map<String, Object>> data = reportDataPort.getLeaveData(filialeId, from, to);
        return render("Export Congés", LEAVE_HEADERS, data, format,
                "conges_" + from.format(DATE_FMT) + "_" + to.format(DATE_FMT));
    }

    @Override
    public ReportResult generateAttendanceExport(UUID filialeId, LocalDate from, LocalDate to, ReportFormat format) {
        List<Map<String, Object>> data = reportDataPort.getAttendanceData(filialeId, from, to);
        return render("Export Présences", ATTENDANCE_HEADERS, data, format,
                "presences_" + from.format(DATE_FMT) + "_" + to.format(DATE_FMT));
    }

    @Override
    public ReportResult generateDisciplinaryReport(UUID filialeId, int year, ReportFormat format) {
        List<Map<String, Object>> data = reportDataPort.getDisciplinaryData(filialeId, year);
        return render("Rapport Disciplinaire", DISCIPLINARY_HEADERS, data, format,
                "rapport_disciplinaire_" + year);
    }

    @Override
    public ReportResult generatePayrollData(UUID filialeId, int year, int month, ReportFormat format) {
        List<Map<String, Object>> data = reportDataPort.getPayrollData(filialeId, year, month);
        return render("Données de Paie", PAYROLL_HEADERS, data, format,
                "donnees_paie_" + year + String.format("%02d", month));
    }

    private ReportResult render(String title, List<String> headers,
                                List<Map<String, Object>> data, ReportFormat format, String baseName) {
        return switch (format) {
            case CSV -> new ReportResult(
                    reportRenderer.renderCsv(headers, data),
                    baseName + ".csv",
                    "text/csv; charset=UTF-8"
            );
            case EXCEL -> new ReportResult(
                    reportRenderer.renderExcel(title, headers, data),
                    baseName + ".xlsx",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            );
            case PDF -> new ReportResult(
                    reportRenderer.renderPdf(title, headers, data),
                    baseName + ".pdf",
                    "application/pdf"
            );
        };
    }
}
