package com.menko.rh.application.usecase;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.in.EmployeeBulkUseCase;
import com.menko.rh.domain.port.out.EmployeeRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployeeBulkUseCaseImpl implements EmployeeBulkUseCase {

    private static final String CSV_HEADER =
            "matricule,prenom,nom,genre,dateNaissance,nationalite,numeroCni,numeroCnps," +
            "emailProfessionnel,emailPersonnel,telephone,adresse,ville,pays," +
            "dateEmbauche,typeContrat,debutContrat,finContrat,statut";

    private final EmployeeRepositoryPort employeeRepository;

    @Override
    @Transactional(readOnly = true)
    public byte[] exportCsv(UUID filialeId) {
        List<Employee> employees = employeeRepository.findAllByFilialeId(filialeId);
        StringBuilder sb = new StringBuilder();
        sb.append(CSV_HEADER).append('\n');
        for (Employee e : employees) {
            sb.append(safe(e.getEmployeeNumber())).append(',')
              .append(safe(e.getFirstName())).append(',')
              .append(safe(e.getLastName())).append(',')
              .append(safe(e.getGender() != null ? e.getGender().name() : null)).append(',')
              .append(safe(e.getDateOfBirth())).append(',')
              .append(safe(e.getNationality())).append(',')
              .append(safe(e.getNationalId())).append(',')
              .append(safe(e.getCnpsNumber())).append(',')
              .append(safe(e.getProfessionalEmail())).append(',')
              .append(safe(e.getPersonalEmail())).append(',')
              .append(safe(e.getPhonePrimary())).append(',')
              .append(safe(e.getAddress())).append(',')
              .append(safe(e.getCity())).append(',')
              .append(safe(e.getCountry())).append(',')
              .append(safe(e.getHireDate())).append(',')
              .append(safe(e.getContractType() != null ? e.getContractType().name() : null)).append(',')
              .append(safe(e.getContractStartDate())).append(',')
              .append(safe(e.getContractEndDate())).append(',')
              .append(safe(e.getEmploymentStatus() != null ? e.getEmploymentStatus().name() : null))
              .append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    @Transactional
    public BulkImportResult importCsv(UUID filialeId, byte[] csvContent, UUID importedBy) {
        String text = new String(csvContent, StandardCharsets.UTF_8);
        String[] lines = text.split("\\r?\\n", -1);

        int created = 0, updated = 0, skipped = 0;
        List<String> errors = new ArrayList<>();

        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;

            String[] cols = line.split(",", -1);
            if (cols.length < 3) {
                errors.add("Ligne " + (i + 1) + " : moins de 3 colonnes, ignorée");
                skipped++;
                continue;
            }

            String matricule = col(cols, 0);
            String prenom    = col(cols, 1);
            String nom       = col(cols, 2);

            if (matricule.isEmpty() || prenom.isEmpty() || nom.isEmpty()) {
                errors.add("Ligne " + (i + 1) + " : matricule/prenom/nom obligatoires");
                skipped++;
                continue;
            }

            try {
                boolean exists = employeeRepository.existsByEmployeeNumberAndFilialeId(matricule, filialeId);
                if (exists) {
                    Employee existing = employeeRepository.findByEmployeeNumber(matricule)
                            .filter(e -> filialeId.equals(e.getFilialeId()))
                            .orElse(null);
                    if (existing == null) { skipped++; continue; }

                    Employee updatedEmployee = existing.toBuilder()
                            .firstName(prenom)
                            .lastName(nom)
                            .gender(parseEnum(GenderType.class, col(cols, 3), existing.getGender()))
                            .dateOfBirth(parseDate(col(cols, 4), existing.getDateOfBirth()))
                            .nationality(colOrDefault(cols, 5, existing.getNationality()))
                            .nationalId(colOrDefault(cols, 6, existing.getNationalId()))
                            .cnpsNumber(colOrDefault(cols, 7, existing.getCnpsNumber()))
                            .professionalEmail(colOrDefault(cols, 8, existing.getProfessionalEmail()))
                            .personalEmail(colOrDefault(cols, 9, existing.getPersonalEmail()))
                            .phonePrimary(colOrDefault(cols, 10, existing.getPhonePrimary()))
                            .address(colOrDefault(cols, 11, existing.getAddress()))
                            .city(colOrDefault(cols, 12, existing.getCity()))
                            .country(colOrDefault(cols, 13, existing.getCountry()))
                            .contractEndDate(parseDate(col(cols, 17), existing.getContractEndDate()))
                            .employmentStatus(parseEnum(EmploymentStatus.class, col(cols, 18), existing.getEmploymentStatus()))
                            .updatedAt(LocalDateTime.now())
                            .updatedBy(importedBy)
                            .build();
                    employeeRepository.save(updatedEmployee);
                    updated++;
                } else {
                    Employee newEmployee = Employee.builder()
                            .id(UUID.randomUUID())
                            .filialeId(filialeId)
                            .employeeNumber(matricule)
                            .firstName(prenom)
                            .lastName(nom)
                            .gender(parseEnum(GenderType.class, col(cols, 3), null))
                            .dateOfBirth(parseDate(col(cols, 4), null))
                            .nationality(col(cols, 5))
                            .nationalId(col(cols, 6))
                            .cnpsNumber(col(cols, 7))
                            .professionalEmail(col(cols, 8))
                            .personalEmail(col(cols, 9))
                            .phonePrimary(col(cols, 10))
                            .address(col(cols, 11))
                            .city(col(cols, 12))
                            .country(col(cols, 13))
                            .hireDate(parseDate(col(cols, 14), null))
                            .contractType(parseEnum(ContractType.class, col(cols, 15), ContractType.CDI))
                            .contractStartDate(parseDate(col(cols, 16), null))
                            .contractEndDate(parseDate(col(cols, 17), null))
                            .employmentStatus(parseEnum(EmploymentStatus.class, col(cols, 18), EmploymentStatus.ACTIVE))
                            .createdBy(importedBy)
                            .createdAt(LocalDateTime.now())
                            .updatedAt(LocalDateTime.now())
                            .build();
                    employeeRepository.save(newEmployee);
                    created++;
                }
            } catch (Exception ex) {
                errors.add("Ligne " + (i + 1) + " : " + ex.getMessage());
                skipped++;
            }
        }
        return new BulkImportResult(created, updated, skipped, errors);
    }

    private String col(String[] cols, int idx) {
        return (idx < cols.length) ? cols[idx].trim() : "";
    }

    private String colOrDefault(String[] cols, int idx, String defaultVal) {
        String v = col(cols, idx);
        return v.isEmpty() ? defaultVal : v;
    }

    private String safe(Object val) {
        return val != null ? val.toString() : "";
    }

    private LocalDate parseDate(String val, LocalDate defaultVal) {
        if (val == null || val.isEmpty()) return defaultVal;
        try { return LocalDate.parse(val); } catch (Exception e) { return defaultVal; }
    }

    private <T extends Enum<T>> T parseEnum(Class<T> type, String val, T defaultVal) {
        if (val == null || val.isEmpty()) return defaultVal;
        try { return Enum.valueOf(type, val.toUpperCase()); } catch (Exception e) { return defaultVal; }
    }
}
