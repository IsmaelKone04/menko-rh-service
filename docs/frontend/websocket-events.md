# Événements temps réel — Menko RH API

> Version 0.10.0 — SSE disponibles (Phase 7 implémentée)

---

## Architecture SSE

```
Client                                    Backend
  │                                          │
  │  GET /api/v1/notifications/stream        │
  │  Authorization: Bearer <token>           │
  │  Accept: text/event-stream               │
  │─────────────────────────────────────────>│
  │                                          │
  │<── event: heartbeat ─────────────────────│  (toutes les 30s)
  │<── event: LEAVE_APPROVED ────────────────│  (si congé approuvé)
  │<── event: NOTIFICATION ──────────────────│  (toute notif in-app)
  │<── event: SESSION_REVOKED ───────────────│  (logout forcé admin)
  │  ... connexion persistante ...           │
```

---

## Connexion SSE

```typescript
const eventSource = new EventSource(
  'http://localhost:8080/api/v1/notifications/stream',
  {
    headers: { Authorization: `Bearer ${accessToken}` }
  }
);

eventSource.addEventListener('NOTIFICATION', (e) => {
  const data = JSON.parse(e.data);
  showToast(data.message);
});

eventSource.addEventListener('heartbeat', () => {
  // connexion maintenue — pas d'action nécessaire
});

eventSource.onerror = () => {
  // Reconnexion automatique avec backoff
  setTimeout(() => reconnectSSE(), 5000);
};
```

> **Note :** Certains navigateurs et proxies coupent les connexions SSE inactives.
> Le heartbeat toutes les 30s maintient la connexion. Implémenter une reconnexion automatique.

---

## Catalogue des événements SSE

### Événements système

| Événement | Déclencheur | Payload |
|---|---|---|
| `heartbeat` | Toutes les 30s | `{ "timestamp": "2026-06-01T10:00:00Z" }` |
| `SESSION_REVOKED` | Admin révoque la session | `{ "reason": "ADMIN_ACTION", "message": "Votre session a été révoquée par un administrateur." }` |
| `ACCOUNT_LOCKED` | 5 tentatives échouées | `{ "lockedUntil": "2026-06-01T11:00:00Z", "reason": "TOO_MANY_ATTEMPTS" }` |

### Événements congés

| Événement | Déclencheur | Payload |
|---|---|---|
| `LEAVE_APPROVED` | Manager/RH approuve un congé | `{ "leaveId": "uuid", "type": "ANNUAL", "startDate": "2026-06-10", "endDate": "2026-06-15", "approvedBy": "Jean Dupont" }` |
| `LEAVE_REJECTED` | Manager/RH refuse un congé | `{ "leaveId": "uuid", "reason": "Période chargée", "rejectedBy": "Jean Dupont" }` |
| `LEAVE_BALANCE_LOW` | Solde congés < seuil critique | `{ "leaveType": "ANNUAL", "remainingDays": 2, "threshold": 3 }` |
| `LEAVE_PENDING_APPROVAL` | Nouvelle demande à valider (pour managers/RH) | `{ "leaveId": "uuid", "requesterName": "Marie Koné", "type": "SICK", "startDate": "2026-06-05" }` |

### Événements évaluations & objectifs

| Événement | Déclencheur | Payload |
|---|---|---|
| `EVALUATION_SCHEDULED` | Évaluation planifiée | `{ "evaluationId": "uuid", "scheduledDate": "2026-06-15", "type": "ANNUAL" }` |
| `EVALUATION_VALIDATED` | RH/Direction valide l'évaluation | `{ "evaluationId": "uuid", "score": 4.2, "validatedBy": "Fatou Diallo" }` |
| `OBJECTIVE_DEADLINE_SOON` | Objectif à J-7 | `{ "objectiveId": "uuid", "title": "Augmenter les ventes de 10%", "dueDate": "2026-06-08" }` |

### Événements formations

| Événement | Déclencheur | Payload |
|---|---|---|
| `TRAINING_ENROLLED` | Inscription confirmée | `{ "trainingId": "uuid", "title": "Spring Boot Advanced", "startDate": "2026-07-01" }` |
| `CERTIFICATION_EXPIRING` | Certification expire dans 30 jours | `{ "certificationId": "uuid", "name": "AWS Solutions Architect", "expiresAt": "2026-07-01" }` |

### Événements recrutement

| Événement | Déclencheur | Payload |
|---|---|---|
| `INTERVIEW_SCHEDULED` | Entretien planifié (pour interviewers) | `{ "interviewId": "uuid", "candidateName": "Amadou Bah", "scheduledAt": "2026-06-10T14:00:00Z", "position": "Développeur Java" }` |
| `CANDIDATE_HIRED` | Candidat converti en employé | `{ "candidateId": "uuid", "employeeId": "uuid", "position": "Développeur Java" }` |

### Événements santé & sécurité

| Événement | Déclencheur | Payload |
|---|---|---|
| `MEDICAL_VISIT_EXPIRING` | Visite médicale expire dans 30 jours | `{ "visitId": "uuid", "employeeName": "Seydou Traoré", "expiresAt": "2026-07-01" }` |
| `MEDICAL_VISIT_EXPIRED` | Visite médicale expirée | `{ "visitId": "uuid", "employeeName": "Seydou Traoré", "expiredAt": "2026-05-01" }` |

### Événements contrats & RH

| Événement | Déclencheur | Payload |
|---|---|---|
| `CONTRACT_EXPIRING_30` | Contrat CDD expire dans 30 jours | `{ "employeeId": "uuid", "employeeName": "Ali Konate", "contractEnd": "2026-07-01" }` |
| `CONTRACT_EXPIRING_7` | Contrat CDD expire dans 7 jours | `{ "employeeId": "uuid", "employeeName": "Ali Konate", "contractEnd": "2026-06-08" }` |
| `INTERNSHIP_ENDING` | Stage se termine dans 7 jours | `{ "internshipId": "uuid", "internName": "Mariam Coulibaly", "endDate": "2026-06-08" }` |

### Événements discipline

| Événement | Déclencheur | Payload |
|---|---|---|
| `DISCIPLINARY_RECORD_CREATED` | Nouvelle sanction créée (pour l'employé concerné) | `{ "recordId": "uuid", "type": "WARNING", "date": "2026-06-01" }` |

### Notification générique in-app

Toutes les autres notifications utilisent l'événement `NOTIFICATION` :

```json
{
  "notificationId": "uuid",
  "type": "SYSTEM",
  "title": "Titre de la notification",
  "message": "Message complet de la notification",
  "link": "/api/v1/leaves/uuid",
  "read": false,
  "createdAt": "2026-06-01T10:00:00Z"
}
```

---

## Webhooks outbound

### Configuration

```
POST /api/v1/webhooks
Authorization: Bearer <token> (ADMIN_RH ou SUPER_ADMIN)
```

```json
{
  "url": "https://your-app.com/menko-webhook",
  "events": ["employee.created", "leave.approved", "contract.expiring"],
  "secret": "your_hmac_secret",
  "active": true
}
```

### Vérification de la signature

Chaque appel webhook inclut le header `X-Menko-Signature: sha256=<hex>`.

```typescript
import { createHmac } from 'crypto';

function verifyWebhookSignature(payload: string, secret: string, signature: string): boolean {
  const expected = 'sha256=' + createHmac('sha256', secret)
    .update(payload)
    .digest('hex');
  return expected === signature;
}

// Dans votre handler Express/Next.js
app.post('/menko-webhook', express.raw({ type: 'application/json' }), (req, res) => {
  const signature = req.headers['x-menko-signature'] as string;
  if (!verifyWebhookSignature(req.body.toString(), process.env.WEBHOOK_SECRET!, signature)) {
    return res.status(401).json({ error: 'Invalid signature' });
  }
  const event = JSON.parse(req.body.toString());
  // Traiter l'événement...
  res.status(200).json({ received: true });
});
```

### Format d'un événement webhook

```json
{
  "eventId": "uuid",
  "event": "employee.created",
  "timestamp": "2026-06-01T10:30:00Z",
  "filialeId": "uuid-filiale",
  "payload": {
    "employeeId": "uuid",
    "matricule": "MKS-2026-0042",
    "firstName": "Ismaël",
    "lastName": "Koné",
    "filialeCode": "DIGITECH"
  },
  "signature": "sha256=abc123..."
}
```

### Catalogue des événements webhook

| Événement | Déclencheur |
|---|---|
| `employee.created` | Nouvel employé créé |
| `employee.updated` | Fiche employé modifiée |
| `employee.terminated` | Employé licencié/démissionnaire |
| `employee.suspended` | Employé suspendu |
| `leave.requested` | Nouvelle demande de congé |
| `leave.approved` | Congé approuvé |
| `leave.rejected` | Congé refusé |
| `evaluation.validated` | Évaluation validée |
| `evaluation.completed` | Évaluation soumise par le manager |
| `document.uploaded` | Document uploadé |
| `document.archived` | Document archivé |
| `recruitment.hired` | Candidat embauché |
| `training.completed` | Formation terminée |
| `certification.obtained` | Nouvelle certification |
| `disciplinary.created` | Sanction disciplinaire créée |
| `contract.expiring_30` | Contrat expire dans 30 jours |
| `contract.expiring_7` | Contrat expire dans 7 jours |
| `medical_visit.expiring` | Visite médicale expire dans 30 jours |
| `payroll_element.created` | Élément de paie créé |
| `internship.ending` | Stage se termine dans 7 jours |
| `internship.converted` | Stagiaire converti en employé |

### Retry automatique

En cas d'échec de livraison (timeout ou HTTP ≠ 2xx) :

| Tentative | Délai |
|---|---|
| 1ère retry | 30 secondes |
| 2ème retry | 5 minutes |
| 3ème retry | 30 minutes |
| 4ème retry | 2 heures |
| Abandon | — (enregistré dans le journal) |

Consulter le journal des livraisons : `GET /api/v1/webhooks/{id}/deliveries`

---

## Polling de secours (si SSE indisponible)

Si la connexion SSE ne peut pas être maintenue :

```
GET /api/v1/notifications?unread=true&page=0&size=10
```

Intervalle recommandé : toutes les **30 secondes**.

Marquer comme lues : `PUT /api/v1/notifications/{id}/read` ou `PUT /api/v1/notifications/read-all`
