# Codes d'erreur — Menko RH API

> Version 0.10.0 — Tous modules (Phases 1–9)

Tous les codes d'erreur suivent le format :

```json
{
  "success": false,
  "error": {
    "code": "ERROR_CODE",
    "message": "Message lisible",
    "details": [],
    "timestamp": "2026-06-01T10:30:00Z",
    "path": "/api/v1/...",
    "requestId": "uuid"
  }
}
```

La propriété `details` contient les erreurs champ par champ pour les erreurs de validation :
```json
"details": [
  { "field": "email", "message": "Format email invalide" },
  { "field": "startDate", "message": "La date de début est obligatoire" }
]
```

---

## Erreurs génériques

| Code | HTTP | Message type | Quand |
|---|---|---|---|
| `VALIDATION_ERROR` | 400 | "Erreur de validation" | Champ manquant ou invalide |
| `UNAUTHORIZED` | 401 | "Authentification requise" | Token absent ou malformé |
| `PERMISSION_DENIED` | 403 | "Vous n'avez pas les droits nécessaires" | Rôle insuffisant |
| `RESOURCE_NOT_FOUND` | 404 | "Ressource introuvable" | ID générique inexistant |
| `RATE_LIMIT_EXCEEDED` | 429 | "Trop de requêtes. Réessayez dans quelques secondes." | Bucket4j dépassé |
| `INTERNAL_ERROR` | 500 | "Une erreur interne est survenue." | Exception non gérée |

> Pour `RATE_LIMIT_EXCEEDED` : le header `Retry-After` indique le délai en secondes avant de réessayer.

---

## Authentification & Sessions (401 / 403)

| Code | HTTP | Quand |
|---|---|---|
| `AUTHENTICATION_FAILED` | 401 | Credentials invalides au login |
| `TOKEN_EXPIRED` | 401 | Access token ou refresh token expiré |
| `TOKEN_REVOKED` | 401 | Token révoqué (logout effectué) |
| `TOKEN_FAMILY_COMPROMISED` | 401 | Refresh token volé détecté → toutes les sessions révoquées |
| `ACCOUNT_LOCKED` | 403 | 5 tentatives échouées → lock 30 min |
| `ACCOUNT_INACTIVE` | 403 | Compte désactivé par un admin |
| `INVALID_PASSWORD_RESET_TOKEN` | 400 | Lien réinitialisation invalide/expiré/déjà utilisé |
| `PASSWORD_TOO_WEAK` | 400 | Mot de passe ne respecte pas les règles de complexité |
| `SESSION_NOT_FOUND` | 404 | Session à révoquer inexistante |

**Action recommandée :**
- `TOKEN_EXPIRED` → appeler `/auth/refresh`, retenter la requête
- `TOKEN_FAMILY_COMPROMISED` → vider les tokens, rediriger vers login + afficher alerte sécurité
- `ACCOUNT_LOCKED` → afficher délai restant + lien "Mot de passe oublié"

---

## Utilisateurs & Administration (Phase 1)

| Code | HTTP | Quand |
|---|---|---|
| `USER_NOT_FOUND` | 404 | Utilisateur inexistant |
| `USER_ALREADY_EXISTS` | 409 | Email déjà utilisé |
| `FILIALE_NOT_FOUND` | 404 | Filiale inexistante |
| `FILIALE_ALREADY_EXISTS` | 409 | Code filiale déjà utilisé |
| `ROLE_NOT_FOUND` | 404 | Rôle inexistant |

---

## Personnel (Phase 2)

| Code | HTTP | Quand |
|---|---|---|
| `EMPLOYEE_NOT_FOUND` | 404 | Employé inexistant |
| `EMPLOYEE_ALREADY_EXISTS` | 409 | Matricule ou email déjà utilisé |
| `EMPLOYEE_WRONG_FILIALE` | 403 | Employé appartient à une autre filiale |
| `EMPLOYEE_CANNOT_DELETE_ACTIVE` | 422 | Impossible de supprimer un employé actif |
| `DEPARTMENT_NOT_FOUND` | 404 | Département inexistant |
| `DEPARTMENT_HAS_EMPLOYEES` | 409 | Impossible de supprimer un département avec des employés |
| `POSITION_NOT_FOUND` | 404 | Poste inexistant |
| `CAREER_HISTORY_NOT_FOUND` | 404 | Historique carrière inexistant |
| `EMERGENCY_CONTACT_NOT_FOUND` | 404 | Contact d'urgence inexistant |
| `BANK_ACCOUNT_NOT_FOUND` | 404 | Compte bancaire inexistant |
| `INVALID_CONTRACT_TYPE` | 400 | Type de contrat invalide |
| `INVALID_EMPLOYEE_STATUS_TRANSITION` | 422 | Transition de statut impossible (ex: actif → actif) |

---

## Documents (Phase 3)

| Code | HTTP | Quand |
|---|---|---|
| `DOCUMENT_NOT_FOUND` | 404 | Document inexistant |
| `DOCUMENT_ACCESS_DENIED` | 403 | Document d'une autre filiale ou catégorie sensible |
| `DOCUMENT_TYPE_NOT_ALLOWED` | 400 | Type de fichier non autorisé (ex: .exe) |
| `DOCUMENT_SIZE_EXCEEDED` | 400 | Fichier dépasse la taille maximale autorisée |
| `DOCUMENT_ALREADY_ARCHIVED` | 409 | Document déjà archivé |
| `DOCUMENT_VERSION_NOT_FOUND` | 404 | Version de document inexistante |
| `STORAGE_ERROR` | 500 | Erreur lors de la sauvegarde du fichier |

---

## Compétences (Phase 3)

| Code | HTTP | Quand |
|---|---|---|
| `SKILL_NOT_FOUND` | 404 | Compétence inexistante dans le référentiel |
| `SKILL_ALREADY_EXISTS` | 409 | Compétence avec ce nom existe déjà |
| `SKILL_LEVEL_INVALID` | 400 | Niveau doit être entre 1 et 5 |
| `EMPLOYEE_SKILL_NOT_FOUND` | 404 | L'employé n'a pas cette compétence |
| `POSITION_SKILL_NOT_FOUND` | 404 | Compétence non requise pour ce poste |

---

## Congés & Absences (Phase 4)

| Code | HTTP | Quand |
|---|---|---|
| `LEAVE_REQUEST_NOT_FOUND` | 404 | Demande de congé inexistante |
| `LEAVE_TYPE_NOT_FOUND` | 404 | Type de congé inexistant |
| `LEAVE_BALANCE_INSUFFICIENT` | 422 | Solde de congés insuffisant |
| `LEAVE_DATES_CONFLICT` | 409 | Chevauchement avec un congé existant |
| `LEAVE_CANNOT_CANCEL_APPROVED` | 422 | Impossible d'annuler un congé déjà approuvé (délai dépassé) |
| `LEAVE_INVALID_DATES` | 400 | Date de fin antérieure à la date de début |
| `LEAVE_WEEKEND_ONLY` | 400 | La période ne contient que des week-ends/jours fériés |
| `LEAVE_CANNOT_APPROVE_OWN` | 422 | Impossible d'approuver sa propre demande |
| `LEAVE_ALREADY_PROCESSED` | 409 | Demande déjà approuvée ou refusée |
| `HOLIDAY_NOT_FOUND` | 404 | Jour férié inexistant |
| `HOLIDAY_ALREADY_EXISTS` | 409 | Jour férié déjà défini pour cette date |

---

## Pointage (Phase 4)

| Code | HTTP | Quand |
|---|---|---|
| `ATTENDANCE_NOT_FOUND` | 404 | Entrée de pointage inexistante |
| `ATTENDANCE_ALREADY_CHECKED_IN` | 409 | Pointage d'entrée déjà enregistré aujourd'hui |
| `ATTENDANCE_NOT_CHECKED_IN` | 422 | Tentative de check-out sans check-in |
| `ATTENDANCE_FUTURE_DATE` | 400 | Date dans le futur |
| `OVERTIME_NOT_FOUND` | 404 | Heure supplémentaire inexistante |
| `OVERTIME_ALREADY_APPROVED` | 409 | Heure supplémentaire déjà approuvée |

---

## Évaluations & Objectifs (Phase 5)

| Code | HTTP | Quand |
|---|---|---|
| `EVALUATION_NOT_FOUND` | 404 | Évaluation inexistante |
| `EVALUATION_TEMPLATE_NOT_FOUND` | 404 | Grille d'évaluation inexistante |
| `EVALUATION_ALREADY_SUBMITTED` | 409 | Évaluation déjà soumise |
| `EVALUATION_ALREADY_VALIDATED` | 409 | Évaluation déjà validée |
| `EVALUATION_CANNOT_SELF_EVALUATE` | 422 | L'évaluateur et l'évalué sont la même personne |
| `EVALUATION_PERIOD_CONFLICT` | 409 | Une évaluation du même type existe déjà pour cette période |
| `OBJECTIVE_NOT_FOUND` | 404 | Objectif inexistant |
| `OBJECTIVE_ALREADY_COMPLETED` | 409 | Objectif déjà marqué comme complété |
| `OBJECTIVE_INVALID_PROGRESS` | 400 | Progression doit être entre 0 et 100 |

---

## Formations & Certifications (Phase 5)

| Code | HTTP | Quand |
|---|---|---|
| `TRAINING_NOT_FOUND` | 404 | Formation inexistante dans le catalogue |
| `TRAINING_ENROLLMENT_NOT_FOUND` | 404 | Inscription inexistante |
| `TRAINING_ALREADY_ENROLLED` | 409 | Employé déjà inscrit à cette formation |
| `TRAINING_FULL` | 422 | Nombre maximum de participants atteint |
| `TRAINING_SESSION_ENDED` | 422 | Session de formation déjà terminée |
| `CERTIFICATION_NOT_FOUND` | 404 | Certification inexistante |
| `CERTIFICATION_ALREADY_EXISTS` | 409 | Certification déjà enregistrée pour cet employé |

---

## Discipline (Phase 5)

| Code | HTTP | Quand |
|---|---|---|
| `DISCIPLINARY_RECORD_NOT_FOUND` | 404 | Dossier disciplinaire inexistant |
| `DISCIPLINARY_TYPE_NOT_FOUND` | 404 | Type de sanction inexistant |
| `DISCIPLINARY_ALREADY_VALIDATED` | 409 | Sanction déjà validée |
| `DISCIPLINARY_CANNOT_SELF_CREATE` | 422 | Impossible de créer une sanction pour soi-même |

---

## Recrutement (Phase 6)

| Code | HTTP | Quand |
|---|---|---|
| `JOB_POSTING_NOT_FOUND` | 404 | Offre de poste inexistante |
| `JOB_POSTING_CLOSED` | 422 | Offre de poste clôturée |
| `CANDIDATE_NOT_FOUND` | 404 | Candidat inexistant |
| `CANDIDATE_ALREADY_EXISTS` | 409 | Candidat avec cet email existe déjà |
| `CANDIDATE_INVALID_STAGE` | 422 | Transition de pipeline invalide |
| `INTERVIEW_NOT_FOUND` | 404 | Entretien inexistant |
| `INTERVIEW_ALREADY_SCHEDULED` | 409 | Entretien déjà planifié pour ce candidat à cette date |
| `INTERVIEW_PAST_DATE` | 400 | Date d'entretien dans le passé |
| `CANDIDATE_ALREADY_HIRED` | 409 | Candidat déjà converti en employé |

---

## Stagiaires (Phase 6)

| Code | HTTP | Quand |
|---|---|---|
| `INTERNSHIP_NOT_FOUND` | 404 | Convention de stage inexistante |
| `INTERNSHIP_ALREADY_ACTIVE` | 409 | Stagiaire avec une convention active existe déjà |
| `INTERNSHIP_DATES_INVALID` | 400 | Date de fin antérieure à la date de début |
| `INTERNSHIP_ALREADY_CONVERTED` | 409 | Stagiaire déjà converti en employé |
| `INTERNSHIP_NOT_COMPLETED` | 422 | Stage non terminé — conversion impossible |

---

## Notifications (Phase 7)

| Code | HTTP | Quand |
|---|---|---|
| `NOTIFICATION_NOT_FOUND` | 404 | Notification inexistante |
| `NOTIFICATION_TEMPLATE_NOT_FOUND` | 404 | Template de notification inexistant |
| `NOTIFICATION_TEMPLATE_ALREADY_EXISTS` | 409 | Template avec ce code existe déjà |
| `SSE_CONNECTION_ERROR` | 500 | Erreur d'établissement de la connexion SSE |

---

## Santé & Sécurité (Phase 7)

| Code | HTTP | Quand |
|---|---|---|
| `MEDICAL_VISIT_NOT_FOUND` | 404 | Visite médicale inexistante |
| `SAFETY_SHEET_NOT_FOUND` | 404 | Fiche de sécurité inexistante |
| `SAFETY_SHEET_ALREADY_EXISTS` | 409 | Fiche déjà créée pour ce poste |
| `ACCIDENT_NOT_FOUND` | 404 | Déclaration d'accident inexistante |

---

## Planning & Shifts (Phase 7)

| Code | HTTP | Quand |
|---|---|---|
| `SHIFT_NOT_FOUND` | 404 | Planning inexistant |
| `SHIFT_TYPE_NOT_FOUND` | 404 | Type de shift inexistant |
| `SHIFT_CONFLICT` | 409 | Conflit horaire détecté pour cet employé |
| `SHIFT_PAST_DATE` | 400 | Impossible de planifier dans le passé |

---

## Paie — Éléments variables (Phase 9)

| Code | HTTP | Quand |
|---|---|---|
| `PAYROLL_ELEMENT_NOT_FOUND` | 404 | Élément de paie inexistant |
| `PAYROLL_ELEMENT_ALREADY_EXISTS` | 409 | Élément déjà enregistré pour ce mois/employé |
| `PAYROLL_ELEMENT_INVALID_TYPE` | 400 | Type d'élément invalide |
| `PAYROLL_EXPORT_EMPTY` | 422 | Aucun élément à exporter pour la période |

---

## Webhooks (Phase 9)

| Code | HTTP | Quand |
|---|---|---|
| `WEBHOOK_NOT_FOUND` | 404 | Webhook inexistant |
| `WEBHOOK_URL_INVALID` | 400 | URL du webhook invalide |
| `WEBHOOK_EVENT_UNKNOWN` | 400 | Événement non reconnu dans le catalogue |
| `WEBHOOK_TEST_FAILED` | 422 | Endpoint de test n'a pas répondu 2xx |
| `WEBHOOK_DELIVERY_NOT_FOUND` | 404 | Livraison webhook inexistante |

---

## Audit (Phase 9)

| Code | HTTP | Quand |
|---|---|---|
| `AUDIT_LOG_NOT_FOUND` | 404 | Log d'audit inexistant |
| `AUDIT_EXPORT_EMPTY` | 422 | Aucun log à exporter pour les critères donnés |

---

## Gestion recommandée côté frontend

```typescript
interface ApiError {
  code: string;
  message: string;
  details?: Array<{ field: string; message: string }>;
  requestId: string;
}

function handleApiError(error: ApiError): void {
  switch (error.code) {

    // Auth — rediriger vers login
    case 'TOKEN_EXPIRED':
      // Géré par l'intercepteur (refresh automatique)
      break;
    case 'TOKEN_FAMILY_COMPROMISED':
      showSecurityAlert('Activité suspecte détectée. Reconnectez-vous.');
      clearTokens();
      redirectToLogin();
      break;
    case 'ACCOUNT_LOCKED':
      showError('Compte verrouillé. Réessayez dans 30 minutes.');
      break;

    // Validation — afficher champ par champ
    case 'VALIDATION_ERROR':
      error.details?.forEach(d => setFieldError(d.field, d.message));
      break;

    // Conflit — feedback UX
    case 'LEAVE_DATES_CONFLICT':
      showError('Vous avez déjà un congé sur cette période.');
      break;
    case 'LEAVE_BALANCE_INSUFFICIENT':
      showError('Solde de congés insuffisant pour cette demande.');
      break;

    // Rate limit
    case 'RATE_LIMIT_EXCEEDED':
      showError('Trop de requêtes. Réessayez dans quelques instants.');
      break;

    // Erreur générique
    default:
      showError(`Erreur (réf: ${error.requestId}). Contactez le support si ça persiste.`);
  }
}
```
