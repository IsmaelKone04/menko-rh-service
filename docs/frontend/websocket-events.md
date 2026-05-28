# Événements temps réel — Menko RH API

> Phase 1 — Version 0.1.0
> **Statut Phase 1 : Infrastructure préparée, endpoints SSE disponibles en Phase 7**

---

## Architecture prévue

Le backend utilisera **Server-Sent Events (SSE)** pour le temps réel :

```
Client  ──GET /api/v1/notifications/stream──>  Backend
        <──event: notification──────────────
        <──event: heartbeat─────────────────
        <──event: alert─────────────────────
```

---

## Événements prévus (Phase 7+)

| Événement | Données | Déclenché par |
|---|---|---|
| `notification` | `{ id, type, title, message, link }` | Action backend |
| `leave_status_changed` | `{ leaveRequestId, newStatus }` | Approbation/refus congé |
| `document_uploaded` | `{ documentId, employeeId }` | Upload document |
| `session_revoked` | `{ reason }` | Logout forcé par admin |
| `account_locked` | `{ reason, unlockAt }` | Verrouillage compte |
| `heartbeat` | `{ timestamp }` | Toutes les 30s |

---

## Webhooks outbound (Phase 9+)

Le backend peut notifier des systèmes externes via des webhooks configurables :

```json
{
  "event": "employee.created",
  "timestamp": "2025-01-15T10:30:00Z",
  "payload": { },
  "signature": "sha256=abc123..."
}
```

La signature HMAC-SHA256 permet au destinataire de vérifier l'authenticité.

---

## Phase 1 — Notification polling

En attendant les SSE (Phase 7), utiliser le polling :

```
GET /api/v1/notifications?unread=true
→ { count: 3, notifications: [...] }
```

Intervalle recommandé : toutes les 30 secondes.
