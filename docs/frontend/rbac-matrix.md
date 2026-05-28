# Matrice RBAC — Menko RH

> Phase 2 — Version 0.2.0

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

## Permissions granulaires Phase 1

| Permission | Code | Module |
|---|---|---|
| Lecture employés | `EMPLOYEE_READ` | PERSONNEL |
| Création/modification employés | `EMPLOYEE_WRITE` | PERSONNEL |
| Suppression employés | `EMPLOYEE_DELETE` | PERSONNEL |
| Demande de congé | `LEAVE_REQUEST_WRITE` | CONGES |
| Approbation de congés | `LEAVE_APPROVE` | CONGES |
| Upload documents | `DOCUMENT_UPLOAD` | DOCUMENTS |
| Lecture documents | `DOCUMENT_READ_SENSITIVE` | DOCUMENTS |
| Consultation paie | `PAYROLL_VIEW` | PAIE |
| Export paie | `PAYROLL_EXPORT` | PAIE |
| Lecture logs d'audit | `AUDIT_LOG_READ` | AUDIT |
| Export rapports PDF | `REPORT_EXPORT_PDF` | RAPPORTS |
| Export rapports Excel | `REPORT_EXPORT_EXCEL` | RAPPORTS |
| Gestion utilisateurs | `USER_MANAGEMENT` | ADMIN |
| Gestion filiales | `FILIALE_MANAGEMENT` | ADMIN |
| Configuration système | `SYSTEM_CONFIG` | ADMIN |

---

## Attribution des permissions par rôle

| Permission | SUPER_ADMIN | ADMIN_RH | RESPONSABLE | DIRECTION | MANAGER | AUDITEUR | EMPLOYE |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| `EMPLOYEE_READ` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ❌ |
| `EMPLOYEE_WRITE` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `EMPLOYEE_DELETE` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `LEAVE_REQUEST_WRITE` | ✅ | ✅ | ✅ | ❌ | ✅ | ❌ | ✅ |
| `LEAVE_APPROVE` | ✅ | ✅ | ✅ | ❌ | ✅ | ❌ | ❌ |
| `DOCUMENT_UPLOAD` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ✅ |
| `DOCUMENT_READ_SENSITIVE` | ✅ | ✅ | ✅ | ❌ | ❌ | ✅ | ❌ |
| `PAYROLL_VIEW` | ✅ | ✅ | ✅ | ✅ | ❌ | ✅ | ❌ |
| `PAYROLL_EXPORT` | ✅ | ✅ | ❌ | ✅ | ❌ | ❌ | ❌ |
| `AUDIT_LOG_READ` | ✅ | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ |
| `REPORT_EXPORT_PDF` | ✅ | ✅ | ✅ | ✅ | ❌ | ❌ | ❌ |
| `REPORT_EXPORT_EXCEL` | ✅ | ✅ | ✅ | ✅ | ❌ | ❌ | ❌ |
| `USER_MANAGEMENT` | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `FILIALE_MANAGEMENT` | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `SYSTEM_CONFIG` | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ |

---

## Matrice accès endpoints Phase 2

### Départements `/api/v1/filiales/{filialeId}/departments`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| POST / (créer) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /{id} (modifier) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /{id} (détail) | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET / (liste) | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /{id}/children | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| PUT /{id}/manager | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /{id}/activate | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /{id}/deactivate | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |

### Postes `/api/v1/filiales/{filialeId}/positions`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| POST / (créer) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /{id} (modifier) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /{id} (détail) | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET / (liste) | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| PUT /{id}/activate | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /{id}/deactivate | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |

### Employés `/api/v1/filiales/{filialeId}/employees`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| POST / (créer) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /{id} (modifier) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /{id} (détail) | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET / (liste paginée) | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| DELETE /{id} | ❌ | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |
| POST /{id}/promote | ❌ | ❌ | ❌ | ✅ | ✅ | ❌ | ✅ |
| POST /{id}/transfer | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /{id}/change-contract | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /{id}/suspend | ❌ | ❌ | ❌ | ✅ | ✅ | ❌ | ✅ |
| POST /{id}/on-leave | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /{id}/return-from-leave | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /{id}/end-probation | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /{id}/terminate | ❌ | ❌ | ❌ | ✅ | ✅ | ❌ | ✅ |
| GET /{id}/career-history | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |

### Contacts d'urgence `.../employees/{employeeId}/emergency-contacts`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| POST / (ajouter) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /{id} (modifier) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET / (liste) | ❌ | ✅ | ❌ | ✅ | ✅ | ❌ | ✅ |
| PUT /{id}/primary | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| DELETE /{id} | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |

### Comptes bancaires `.../employees/{employeeId}/bank-accounts`

| Endpoint | EMPLOYE | MANAGER | DIRECTION | RESPONSABLE | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| POST / (ajouter) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /{id} (modifier) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET / (liste) | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /{id}/primary | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /{id}/deactivate | ❌ | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |

> **Note :** Les comptes bancaires sont les données les plus sensibles — seuls `ADMIN_RH` et `SUPER_ADMIN` y ont accès.

---

## Matrice accès endpoints Phase 1

| Endpoint | EMPLOYE | MANAGER | DIRECTION | ADMIN_RH | AUDITEUR | SUPER_ADMIN |
|---|:---:|:---:|:---:|:---:|:---:|:---:|
| POST /auth/login | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /auth/refresh | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /auth/logout | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /auth/me | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| PUT /auth/me | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| PUT /auth/me/password | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /sessions | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /admin/users | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /admin/users | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| PUT /admin/users/{id} | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| POST /admin/users/{id}/unlock | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /filiales | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |
| POST /filiales | ❌ | ❌ | ❌ | ❌ | ❌ | ✅ |
| GET /roles | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ |
| GET /audit/logs | ❌ | ❌ | ❌ | ❌ | ✅ | ✅ |

---

## Isolation multi-filiale

Un utilisateur ne peut accéder qu'aux données de **sa propre filiale** (encodée dans son JWT).

```
Token JWT contient : { filialeId: "uuid-filiale-A" }
```

- Un `ADMIN_RH` de Menko SARL ne voit **pas** les employés de Menko Building.
- Le `SUPER_ADMIN` a `filialeId: null` → accès à toutes les filiales.
- Filtrage automatique côté serveur — pas besoin de filtrer côté frontend.

---

## Gestion de l'affichage conditionnel

Utiliser les `roles` et `permissions` du JWT pour masquer les éléments UI :

```typescript
// Exemple React
const { roles, permissions } = useAuth();

const canManageUsers = permissions.includes('USER_MANAGEMENT');
const canExportReports = permissions.includes('REPORT_EXPORT_PDF');
const isSuperAdmin = roles.includes('SUPER_ADMIN');

// Dans le composant
{canManageUsers && <UserManagementMenu />}
{isSuperAdmin && <FilialeManagementMenu />}
```

> Ne jamais se fier uniquement au frontend pour la sécurité — le backend re-vérifie systématiquement les droits.
