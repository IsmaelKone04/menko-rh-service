# Guide de pagination — Menko RH API

> Version 0.10.0 — Tous modules (Phases 1–9)

---

## Format standard

Tous les endpoints de liste retournent une réponse paginée :

```json
{
  "success": true,
  "data": {
    "content": [],
    "page": 0,
    "size": 20,
    "totalElements": 150,
    "totalPages": 8,
    "first": true,
    "last": false,
    "sort": "createdAt,desc"
  }
}
```

---

## Paramètres de requête

| Paramètre | Type | Défaut | Max | Description |
|---|---|---|---|---|
| `page` | integer | `0` | — | Page demandée (base 0) |
| `size` | integer | `20` | `100` | Éléments par page |
| `sort` | string | `createdAt,desc` | — | `champ,direction` |

### Directions de tri

- `asc` — croissant
- `desc` — décroissant

### Exemple complet

```
GET /api/v1/filiales/{id}/employees?page=2&size=10&sort=lastName,asc&search=koné&status=ACTIVE
```

---

## Filtres communs disponibles

| Paramètre | Type | Description |
|---|---|---|
| `search` | string | Recherche textuelle (nom, email, matricule…) |
| `filiale` | string | Code filiale : `HOLDING`, `SARL`, `BUILDING`, `DIGITECH`, `AGRO` |
| `status` | string | Statut de l'entité (dépend du module) |
| `departmentId` | UUID | Filtrer par département |
| `managerId` | UUID | Filtrer par manager |
| `dateFrom` | ISO date | Date de début (format `YYYY-MM-DD`) |
| `dateTo` | ISO date | Date de fin (format `YYYY-MM-DD`) |

---

## Champs de tri disponibles par ressource

### Authentification
**Historique connexions** (`/sessions/login-history`)
- `createdAt`

**Utilisateurs** (`/admin/users`)
- `lastName`, `firstName`, `email`, `createdAt`, `lastLoginAt`

### Personnel
**Employés** (`/employees`)
- `lastName`, `firstName`, `matricule`, `contractType`, `hireDate`, `createdAt`

**Historique carrière** (`/employees/{id}/career-history`)
- `effectiveDate`, `createdAt`

### Structure organisationnelle
**Départements** (`/departments`)
- `name`, `code`, `createdAt`

**Postes** (`/positions`)
- `title`, `code`, `department.name`, `createdAt`

### Documents
**Documents** (`/documents`)
- `fileName`, `category`, `uploadedAt`, `size`

**Versions** (`/documents/{id}/versions`)
- `version`, `createdAt`

### Compétences
**Référentiel** (`/skills`)
- `name`, `category`, `createdAt`

**Compétences employé** (`/employees/{id}/skills`)
- `skill.name`, `level`, `updatedAt`

### Congés
**Demandes** (`/leaves`)
- `startDate`, `endDate`, `createdAt`, `status`, `leaveType.name`

**Types de congé** (`/leave-types`)
- `name`, `createdAt`

**Jours fériés** (`/holidays`)
- `date`, `name`

### Pointage
**Pointages** (`/attendance`)
- `date`, `checkInTime`, `checkOutTime`, `createdAt`

**Heures supplémentaires** (`/attendance/overtime`)
- `date`, `hours`, `status`, `createdAt`

### Évaluations
**Évaluations** (`/evaluations`)
- `scheduledDate`, `type`, `status`, `score`, `createdAt`

**Objectifs** (`/evaluations/objectives`)
- `dueDate`, `title`, `progress`, `status`, `createdAt`

**Templates** (`/evaluations/templates`)
- `name`, `type`, `createdAt`

### Formations
**Catalogue** (`/training/catalogue`)
- `title`, `startDate`, `cost`, `createdAt`

**Inscriptions** (`/training/enrollments`)
- `training.startDate`, `status`, `createdAt`

**Certifications** (`/training/certifications`)
- `name`, `obtainedAt`, `expiresAt`

### Discipline
**Dossiers** (`/disciplinary-records`)
- `date`, `type`, `status`, `createdAt`

**Types** (`/disciplinary-records/types`)
- `name`, `severity`, `createdAt`

### Recrutement
**Offres** (`/recruitment/job-postings`)
- `title`, `publishedAt`, `closingDate`, `status`, `createdAt`

**Candidats** (`/recruitment/candidates`)
- `lastName`, `firstName`, `currentStage`, `score`, `createdAt`

**Entretiens** (`/recruitment/interviews`)
- `scheduledAt`, `status`, `createdAt`

### Stagiaires
**Conventions** (`/internships`)
- `startDate`, `endDate`, `internLastName`, `status`, `createdAt`

### Notifications
**Notifications** (`/notifications`)
- `createdAt`, `read`, `type`

**Templates** (`/notifications/templates`)
- `code`, `createdAt`

### Santé & Sécurité
**Visites médicales** (`/health-safety/medical-visits`)
- `visitDate`, `nextVisitDate`, `result`, `createdAt`

**Fiches de sécurité** (`/health-safety/safety-sheets`)
- `position.title`, `createdAt`, `updatedAt`

**Accidents** (`/health-safety/accidents`)
- `date`, `severity`, `createdAt`

### Planning & Shifts
**Plannings** (`/shifts/schedules`)
- `weekStartDate`, `department.name`, `createdAt`

**Types de shift** (`/shifts/shift-types`)
- `name`, `startTime`, `createdAt`

### Dashboard
**Alertes** (`/dashboard/alerts`)
- `priority`, `createdAt`

### Rapports
*Les endpoints de rapport sont non-paginés — retournent le document complet (PDF/Excel/CSV).*

### Audit
**Logs d'audit** (`/audit/logs`)
- `timestamp`, `entityType`, `action`, `actorEmail`

**Logs de sécurité** (`/audit/security-logs`)
- `timestamp`, `eventType`, `actorEmail`

### Paie
**Éléments variables** (`/payroll-elements`)
- `month`, `employeeLastName`, `type`, `createdAt`

### Webhooks
**Webhooks** (`/webhooks`)
- `name`, `createdAt`, `active`

**Livraisons** (`/webhooks/{id}/deliveries`)
- `createdAt`, `event`, `statusCode`

---

## Implémentation recommandée (TypeScript)

```typescript
interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
  sort: string;
}

interface PageParams {
  page?: number;
  size?: number;
  sort?: string;
  [key: string]: string | number | boolean | undefined;
}

async function fetchPage<T>(url: string, params: PageParams = {}): Promise<PageResponse<T>> {
  const query = new URLSearchParams();
  query.set('page', String(params.page ?? 0));
  query.set('size', String(params.size ?? 20));
  query.set('sort', params.sort ?? 'createdAt,desc');

  for (const [key, value] of Object.entries(params)) {
    if (!['page', 'size', 'sort'].includes(key) && value !== undefined) {
      query.set(key, String(value));
    }
  }

  const response = await apiClient.get(`${url}?${query}`);
  return response.data.data as PageResponse<T>;
}

// Exemples
const employees = await fetchPage<EmployeeResponse>('/api/v1/filiales/uuid/employees', {
  page: 0, size: 20, sort: 'lastName,asc', search: 'koné', status: 'ACTIVE'
});

const leaves = await fetchPage<LeaveResponse>('/api/v1/leaves', {
  page: 0, size: 50, sort: 'startDate,desc', dateFrom: '2026-01-01', dateTo: '2026-12-31'
});
```

---

## Gestion des cas limites

| Cas | Comportement |
|---|---|
| `page` >= `totalPages` | Retourne une page vide (`content: []`) |
| `size` > 100 | Retourne `400 VALIDATION_ERROR` |
| `sort` sur champ inexistant | Ignoré, utilise le tri par défaut |
| `search` vide | Ignoré (retourne tous les résultats) |
