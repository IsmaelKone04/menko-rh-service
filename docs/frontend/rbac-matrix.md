# Matrice RBAC — Menko RH

> Version 0.10.0 — Tous modules (Phases 1–9)

---

## Rôles disponibles

| Rôle | Code | Scope | Description |
|---|---|---|---|
| Super Administrateur | `SUPER_ADMIN` | Global | Accès total — toutes filiales |
| Administrateur RH | `ADMIN_RH` | Filiale | Gestion RH complète d'une filiale |
| Responsable Filiale | `RESPONSABLE_FILIALE` | Filiale | Lecture étendue + validations |
| Direction | `DIRECTION` | Filiale | Tableaux de bord et rapports |
| Manager | `MANAGER` | Équipe | Gestion de son équipe directe |
| Auditeur | `AUDITEUR` | Global/Filiale | Lecture seule + accès logs |
| Employé | `EMPLOYE` | Soi-même | Données personnelles uniquement |

---

## Permissions granulaires — tableau complet

| Permission | Module | Description |
|---|---|---|
| `EMPLOYEE_READ` | Personnel | Lecture des fiches employés |
| `EMPLOYEE_WRITE` | Personnel | Création et modification des employés |
| `EMPLOYEE_DELETE` | Personnel | Suppression/archivage d'employés |
| `LEAVE_REQUEST_WRITE` | Congés | Soumettre une demande de congé |
| `LEAVE_APPROVE` | Congés | Approuver ou refuser un congé |
| `LEAVE_MANAGE` | Congés | Gérer types, soldes, jours fériés |
| `ATTENDANCE_READ` | Pointage | Consulter les pointages |
| `ATTENDANCE_MANAGE` | Pointage | Créer/corriger des pointages |
| `DOCUMENT_UPLOAD` | Documents | Uploader des documents |
| `DOCUMENT_READ_SENSITIVE` | Documents | Accès aux documents sensibles (contrats, sanctions) |
| `DOCUMENT_MANAGE` | Documents | Archiver, désarchiver, gérer catégories |
| `SKILL_READ` | Compétences | Consulter le référentiel et les niveaux |
| `SKILL_MANAGE` | Compétences | Créer/modifier le référentiel compétences |
| `EVALUATION_READ` | Évaluations | Consulter les évaluations |
| `EVALUATION_MANAGE` | Évaluations | Créer, modifier, valider les évaluations |
| `OBJECTIVE_MANAGE` | Objectifs | Créer et suivre les objectifs SMART |
| `TRAINING_READ` | Formations | Consulter le catalogue et inscriptions |
| `TRAINING_MANAGE` | Formations | Gérer catalogue, inscriptions, certifications |
| `DISCIPLINE_READ` | Discipline | Consulter le dossier disciplinaire |
| `DISCIPLINE_MANAGE` | Discipline | Créer et gérer les sanctions |
| `RECRUITMENT_VIEW` | Recrutement | Consulter les offres et candidats |
| `RECRUITMENT_MANAGE` | Recrutement | Gérer offres, candidats, entretiens |
| `INTERNSHIP_MANAGE` | Stagiaires | Gérer les conventions et évaluations de stage |
| `NOTIFICATION_MANAGE` | Notifications | Gérer templates et préférences globales |
| `HEALTH_READ` | Santé & Sécurité | Consulter les visites médicales |
| `HEALTH_MANAGE` | Santé & Sécurité | Gérer visites, fiches sécurité, accidents |
| `SHIFT_READ` | Planning | Consulter les plannings |
| `SHIFT_MANAGE` | Planning | Créer et modifier les plannings |
| `PAYROLL_VIEW` | Paie | Consulter les éléments de paie |
| `PAYROLL_EXPORT` | Paie | Exporter les données de paie |
| `PAYROLL_MANAGE` | Paie | Saisir les éléments variables |
| `AUDIT_LOG_READ` | Audit | Consulter les logs d'audit |
| `REPORT_EXPORT_PDF` | Rapports | Exporter en PDF |
| `REPORT_EXPORT_EXCEL` | Rapports | Exporter en Excel/CSV |
| `WEBHOOK_MANAGE` | Webhooks | Configurer les webhooks outbound |
| `USER_MANAGEMENT` | Admin | Gérer les comptes utilisateurs |
| `FILIALE_MANAGEMENT` | Admin | Gérer les filiales |
| `SYSTEM_CONFIG` | Admin | Configuration système |

---

## Attribution par rôle

| Permission | SUPER_ADMIN | ADMIN_RH | RESPONSABLE | DIRECTION | MANAGER | AUDITEUR | EMPLOYE |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| `EMPLOYEE_READ` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ❌ |
| `EMPLOYEE_WRITE` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `EMPLOYEE_DELETE` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `LEAVE_REQUEST_WRITE` | ✅ | ✅ | ✅ | ❌ | ✅ | ❌ | ✅ |
| `LEAVE_APPROVE` | ✅ | ✅ | ✅ | ❌ | ✅ | ❌ | ❌ |
| `LEAVE_MANAGE` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `ATTENDANCE_READ` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `ATTENDANCE_MANAGE` | ✅ | ✅ | ❌ | ❌ | ✅ | ❌ | ❌ |
| `DOCUMENT_UPLOAD` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ✅ |
| `DOCUMENT_READ_SENSITIVE` | ✅ | ✅ | ✅ | ❌ | ❌ | ✅ | ❌ |
| `DOCUMENT_MANAGE` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `SKILL_READ` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `SKILL_MANAGE` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `EVALUATION_READ` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `EVALUATION_MANAGE` | ✅ | ✅ | ❌ | ❌ | ✅ | ❌ | ❌ |
| `OBJECTIVE_MANAGE` | ✅ | ✅ | ❌ | ❌ | ✅ | ❌ | ✅ |
| `TRAINING_READ` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `TRAINING_MANAGE` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `DISCIPLINE_READ` | ✅ | ✅ | ✅ | ✅ | ❌ | ✅ | ❌ |
| `DISCIPLINE_MANAGE` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `RECRUITMENT_VIEW` | ✅ | ✅ | ✅ | ✅ | ✅ | ❌ | ❌ |
| `RECRUITMENT_MANAGE` | ✅ | ✅ | ❌ | ❌ | ✅ | ❌ | ❌ |
| `INTERNSHIP_MANAGE` | ✅ | ✅ | ❌ | ❌ | ✅ | ❌ | ❌ |
| `NOTIFICATION_MANAGE` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `HEALTH_READ` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `HEALTH_MANAGE` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `SHIFT_READ` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `SHIFT_MANAGE` | ✅ | ✅ | ❌ | ❌ | ✅ | ❌ | ❌ |
| `PAYROLL_VIEW` | ✅ | ✅ | ✅ | ✅ | ❌ | ✅ | ❌ |
| `PAYROLL_EXPORT` | ✅ | ✅ | ❌ | ✅ | ❌ | ❌ | ❌ |
| `PAYROLL_MANAGE` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `AUDIT_LOG_READ` | ✅ | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ |
| `REPORT_EXPORT_PDF` | ✅ | ✅ | ✅ | ✅ | ❌ | ❌ | ❌ |
| `REPORT_EXPORT_EXCEL` | ✅ | ✅ | ✅ | ✅ | ❌ | ❌ | ❌ |
| `WEBHOOK_MANAGE` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `USER_MANAGEMENT` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `FILIALE_MANAGEMENT` | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `SYSTEM_CONFIG` | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |

---

## Matrice endpoints par module

### Authentification `/api/v1/auth`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| POST /auth/login | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /auth/refresh | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /auth/logout | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /auth/logout-all | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /auth/me | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| PUT /auth/me | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| PUT /auth/me/password | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /auth/forgot-password | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /auth/reset-password | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /sessions | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| DELETE /sessions/{id} | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |

### Administration `/api/v1/admin`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| GET /admin/users | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /admin/users | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /admin/users/{id} | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /admin/users/{id}/unlock | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /filiales | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |
| POST /filiales | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |
| PUT /filiales/{id} | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |
| GET /roles | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |

### Personnel `/api/v1/filiales/{filialeId}/employees`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| POST / | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET / | ❌ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /{id} | ✅² | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| PUT /{id} | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| DELETE /{id} | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |
| POST /{id}/promote | ❌ | ❌ | ❌ | ✅ | ✅ | ❌ | ✅ |
| POST /{id}/transfer | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /{id}/suspend | ❌ | ❌ | ❌ | ✅ | ✅ | ❌ | ✅ |
| POST /{id}/terminate | ❌ | ❌ | ❌ | ✅ | ✅ | ❌ | ✅ |
| GET /{id}/career-history | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |

> ¹ MANAGER : voit uniquement les employés de son équipe directe.
> ² EMPLOYE : voit uniquement sa propre fiche.

### Structure organisationnelle

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| GET /departments | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /departments | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /departments/{id} | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /positions | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /positions | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /org-chart | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |

### Documents `/api/v1/documents`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| POST / (upload) | ✅³ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /{id} (download) | ✅³ | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ |
| GET / (liste) | ✅³ | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ |
| DELETE /{id} (archiver) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /{id}/versions | ❌ | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ |

> ³ EMPLOYE : uniquement ses propres documents non-sensibles.

### Compétences `/api/v1/skills`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| GET /skills (référentiel) | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /skills | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /employees/{id}/skills | ✅⁴ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| PUT /employees/{id}/skills | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /employees/{id}/skills/gap | ❌ | ✅¹ | ✅ | ✅ | ✅ | ❌ | ✅ |

> ⁴ EMPLOYE : uniquement ses propres compétences.

### Congés `/api/v1/leaves`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| POST / (demande) | ✅ | ✅ | ✅ | ✅ | ✅ | ❌ | ✅ |
| GET / (liste équipe) | ✅⁴ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /{id}/approve | ❌ | ✅¹ | ❌ | ✅ | ✅ | ❌ | ✅ |
| POST /{id}/reject | ❌ | ✅¹ | ❌ | ✅ | ✅ | ❌ | ✅ |
| GET /balance | ✅⁴ | ✅¹ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /calendar | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /leave-types | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /leave-types | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /holidays | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /holidays | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |

### Pointage `/api/v1/attendance`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| POST /check-in | ✅⁴ | ✅ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /check-out | ✅⁴ | ✅ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET / (liste) | ✅⁴ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| PUT /{id}/correct | ❌ | ✅¹ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /overtime | ✅⁴ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /overtime/{id}/approve | ❌ | ✅¹ | ❌ | ✅ | ✅ | ❌ | ✅ |
| GET /monthly-report | ❌ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |

### Évaluations `/api/v1/evaluations`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| POST / | ❌ | ✅¹ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET / | ✅⁴ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /{id} | ✅⁴ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /{id}/submit | ❌ | ✅¹ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /{id}/validate | ❌ | ❌ | ❌ | ✅ | ✅ | ❌ | ✅ |
| GET /templates | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /templates | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /objectives | ✅⁴ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /objectives | ✅⁴ | ✅¹ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /objectives/{id}/progress | ✅⁴ | ✅¹ | ❌ | ❌ | ✅ | ❌ | ✅ |

### Formations & Certifications `/api/v1/training`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| GET /catalogue | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /catalogue | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /enrollments | ✅⁴ | ✅¹ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /enrollments | ✅⁴ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| PUT /enrollments/{id}/complete | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /certifications | ✅⁴ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /certifications | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /annual-plan | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |

### Discipline `/api/v1/disciplinary-records`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| POST / | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET / | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /{id} | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /{id}/validate | ❌ | ❌ | ✅ | ✅ | ✅ | ❌ | ✅ |
| GET /types | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /types | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |

### Recrutement `/api/v1/recruitment`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| GET /job-postings | ❌ | ✅ | ✅ | ✅ | ✅ | ❌ | ✅ |
| POST /job-postings | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /candidates | ❌ | ✅¹ | ✅ | ✅ | ✅ | ❌ | ✅ |
| POST /candidates | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /candidates/{id}/stage | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /interviews | ❌ | ✅¹ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /interviews/{id}/feedback | ❌ | ✅¹ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /candidates/{id}/hire | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |

### Stagiaires `/api/v1/internships`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| POST / | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET / | ❌ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /{id} | ❌ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| PUT /{id} | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /{id}/evaluate | ❌ | ✅¹ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /{id}/convert-to-employee | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /{id}/certificate | ❌ | ✅¹ | ❌ | ❌ | ✅ | ❌ | ✅ |

### Notifications `/api/v1/notifications`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| GET / (mes notifs) | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| PUT /{id}/read | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| PUT /read-all | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /stream (SSE) | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /preferences | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| PUT /preferences | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /templates | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /templates | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |

### Santé & Sécurité `/api/v1/health-safety`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| GET /medical-visits | ✅⁴ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /medical-visits | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /medical-visits/{id} | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /safety-sheets | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /safety-sheets | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /accidents | ✅⁴ | ✅¹ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /accidents | ❌ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |

### Planning & Shifts `/api/v1/shifts`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| GET /schedules | ✅⁴ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /schedules | ❌ | ✅¹ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /schedules/{id} | ❌ | ✅¹ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /shift-types | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /shift-types | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /conflicts | ❌ | ✅¹ | ❌ | ❌ | ✅ | ❌ | ✅ |

### Dashboard `/api/v1/dashboard`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| GET /stats | ❌ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /headcount | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /turnover | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /absenteeism | ❌ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /age-pyramid | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /alerts | ❌ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |

### Rapports `/api/v1/reports`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| GET /personnel-registry | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /monthly-hr | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /leaves-summary | ❌ | ✅¹ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /discipline-report | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /export (PDF/Excel/CSV) | ❌ | ❌ | ✅ | ✅ | ✅ | ❌ | ✅ |

### Audit `/api/v1/audit`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| GET /logs | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ✅ |
| GET /security-logs | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ✅ |
| POST /logs/export | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ | ✅ |

### Paie — Éléments variables `/api/v1/payroll-elements`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| GET / | ❌ | ❌ | ✅ | ❌ | ✅ | ✅ | ✅ |
| POST / | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /{id} | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /export | ❌ | ❌ | ✅ | ❌ | ✅ | ❌ | ✅ |

### Webhooks `/api/v1/webhooks`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| GET / | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST / | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /{id} | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| DELETE /{id} | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /events-catalog | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /{id}/deliveries | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /{id}/test | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |

### Configuration multi-filiales `/api/v1/config`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| GET /filiale-settings | ❌ | ❌ | ❌ | ✅ | ✅ | ❌ | ✅ |
| PUT /filiale-settings | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /workflow-config | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /workflow-config | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /feature-flags | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /feature-flags | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |

---

## Isolation multi-filiale

Un utilisateur ne peut accéder qu'aux données de **sa propre filiale** (encodée dans le JWT).

```json
{ "filialeId": "uuid-filiale-menko-sarl" }
```

- Un `ADMIN_RH` de Menko SARL ne voit **pas** les données de Menko Building.
- Le `SUPER_ADMIN` a `filialeId: null` → accès cross-filiales avec paramètre `?filiale=`.
- Filtrage automatique côté serveur — le frontend n'a pas à gérer cela.

---

## Affichage conditionnel (pseudo-code)

```typescript
const { roles, permissions } = useAuth();

// Vérifier une permission
const canManageEmployees = permissions.includes('EMPLOYEE_WRITE');
const canApproveLeaves   = permissions.includes('LEAVE_APPROVE');
const canViewPayroll     = permissions.includes('PAYROLL_VIEW');
const canExport          = permissions.includes('REPORT_EXPORT_PDF');
const canReadAudit       = permissions.includes('AUDIT_LOG_READ');
const isSuperAdmin       = roles.includes('SUPER_ADMIN');

// Exemple d'affichage conditionnel
{canManageEmployees && <CreateEmployeeButton />}
{canApproveLeaves   && <PendingLeavesPanel />}
{isSuperAdmin       && <FilialeSwitcher />}
```

> Le backend re-vérifie systématiquement les droits. Le filtrage côté frontend est uniquement pour l'UX.
