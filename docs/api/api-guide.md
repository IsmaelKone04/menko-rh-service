# Guide API — Swagger & Postman

**Base URL :** `http://localhost:8080/api/v1`
**Swagger UI :** `http://localhost:8080/swagger-ui.html`
**OpenAPI JSON :** `http://localhost:8080/v3/api-docs`

---

## 1. Swagger UI

### Accès

L'application démarre avec Swagger UI activé sur tous les profils (dev et prod).

```
http://localhost:8080/swagger-ui.html
```

### Navigation

Les endpoints sont organisés par **tags fonctionnels** :

| Tag Swagger | Modules couverts |
|---|---|
| `Authentication` | Login, logout, refresh token, reset password |
| `Employees` | CRUD employés, historique carrière, statuts |
| `Organization` | Filiales, départements, postes, organigramme |
| `Documents` | Upload, download, versioning, archivage |
| `Skills` | Référentiel compétences, niveaux, gap analysis |
| `Evaluations` | Évaluations périodiques, objectifs SMART |
| `Internships` | Conventions de stage, évaluations, attestations |
| `Leaves` | Demandes de congé, soldes, jours fériés |
| `Attendance` | Pointage, heures supplémentaires, rapports |
| `Recruitment` | Offres, candidats, pipeline, entretiens |
| `Training` | Formations, certifications, plan annuel |
| `Discipline` | Sanctions, workflow, historique |
| `Notifications` | In-app, SSE, templates, préférences |
| `Health & Safety` | Visites médicales, fiches sécurité |
| `Planning` | Shifts, plannings hebdomadaires |
| `Dashboard` | KPIs, effectifs, taux turnover/absentéisme |
| `Reports` | Export PDF, Excel, CSV, rapports planifiés |
| `Audit` | Journal d'audit, export, sécurité |
| `Payroll Elements` | Éléments variables de paie |
| `Webhooks` | Configuration, catalogue, journal |
| `Configuration` | Paramètres filiale, workflows, feature flags |

### Authentification dans Swagger UI

1. Appeler `POST /api/v1/auth/login` avec vos identifiants
2. Copier l'`accessToken` de la réponse
3. Cliquer sur le bouton **Authorize** (cadenas en haut à droite)
4. Saisir : `Bearer <accessToken>`
5. Tous les endpoints protégés utilisent maintenant ce token

---

## 2. Export OpenAPI

### Export JSON

```bash
# Depuis un navigateur ou curl (application démarrée)
curl http://localhost:8080/v3/api-docs > docs/api/openapi.json

# Format YAML
curl http://localhost:8080/v3/api-docs.yaml > docs/api/openapi.yaml
```

Le fichier JSON est utilisable directement dans :
- **Postman** (import)
- **Insomnia**
- **Stoplight**
- **Swagger Editor** (https://editor.swagger.io)

---

## 3. Collection Postman

### Import depuis OpenAPI

1. Ouvrir Postman
2. **File → Import**
3. Sélectionner `docs/api/openapi.json` (ou coller l'URL `http://localhost:8080/v3/api-docs`)
4. Postman génère automatiquement tous les endpoints avec exemples

### Variables d'environnement Postman

Créer un environnement Postman avec ces variables :

| Variable | Valeur dev | Description |
|---|---|---|
| `base_url` | `http://localhost:8080` | URL de base |
| `access_token` | (vide — rempli par script) | JWT access token |
| `refresh_token` | (vide — rempli par script) | Refresh token |

### Script de login automatique

Dans la requête `POST /api/v1/auth/login`, onglet **Tests** :

```javascript
const response = pm.response.json();
if (response.success) {
    pm.environment.set("access_token", response.data.accessToken);
    pm.environment.set("refresh_token", response.data.refreshToken);
    console.log("Tokens enregistrés ✓");
}
```

Dans chaque requête protégée, onglet **Authorization** :
- Type : `Bearer Token`
- Token : `{{access_token}}`

### Script de refresh automatique

Pour renouveler automatiquement le token expiré, ajouter dans **Collection → Pre-request Script** :

```javascript
const expiresAt = pm.environment.get("token_expires_at");
const now = Date.now();

if (!expiresAt || now > parseInt(expiresAt) - 30000) {
    pm.sendRequest({
        url: pm.environment.get("base_url") + "/api/v1/auth/refresh",
        method: "POST",
        header: { "Content-Type": "application/json" },
        body: {
            mode: "raw",
            raw: JSON.stringify({ refreshToken: pm.environment.get("refresh_token") })
        }
    }, (err, res) => {
        if (!err && res.json().success) {
            const data = res.json().data;
            pm.environment.set("access_token", data.accessToken);
            pm.environment.set("refresh_token", data.refreshToken);
            pm.environment.set("token_expires_at", String(Date.now() + 14 * 60 * 1000));
        }
    });
}
```

---

## 4. Format de réponse standardisé

Toutes les réponses suivent ce format :

### Succès

```json
{
  "success": true,
  "message": "Opération réussie",
  "data": { },
  "timestamp": "2026-06-01T10:30:00Z",
  "requestId": "a1b2c3d4-..."
}
```

### Erreur

```json
{
  "success": false,
  "error": {
    "code": "EMPLOYEE_NOT_FOUND",
    "message": "Employé introuvable",
    "details": [],
    "timestamp": "2026-06-01T10:30:00Z",
    "path": "/api/v1/employees/123",
    "requestId": "a1b2c3d4-..."
  }
}
```

### Réponse paginée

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

## 5. Conventions URL

| Type | Pattern | Exemple |
|---|---|---|
| Versioning | `/api/v1/` | `/api/v1/employees` |
| Liste + filtres | `GET /resources?search=&status=` | `/api/v1/employees?search=koné&filiale=SARL` |
| Tri | `?sort=field,direction` | `?sort=lastName,asc` |
| Pagination | `?page=0&size=20` | `?page=1&size=50` |
| Ressource unique | `GET /resources/{id}` | `/api/v1/employees/123` |
| Action sur ressource | `POST /resources/{id}/action` | `/api/v1/leaves/45/approve` |
| Sous-ressource | `GET /resources/{id}/sub` | `/api/v1/employees/123/documents` |

### Filtres communs

| Paramètre | Type | Description |
|---|---|---|
| `search` | string | Recherche textuelle full-text |
| `filiale` | string | Code filiale (`HOLDING`, `SARL`, `BUILDING`, `DIGITECH`, `AGRO`) |
| `status` | string | Statut de l'entité |
| `dateFrom` | ISO date | Date de début |
| `dateTo` | ISO date | Date de fin |
| `departmentId` | UUID | Filtrer par département |
| `managerId` | UUID | Filtrer par manager |

---

## 6. Codes HTTP utilisés

| Code | Signification | Quand |
|---|---|---|
| `200 OK` | Succès | GET, PUT, PATCH réussis |
| `201 Created` | Ressource créée | POST réussi |
| `204 No Content` | Succès sans corps | DELETE réussi |
| `400 Bad Request` | Requête invalide | Validation échouée |
| `401 Unauthorized` | Non authentifié | Token absent ou expiré |
| `403 Forbidden` | Non autorisé | Rôle insuffisant |
| `404 Not Found` | Ressource absente | ID inexistant |
| `409 Conflict` | Conflit | Doublon (matricule, email…) |
| `422 Unprocessable Entity` | Règle métier | Solde congés insuffisant, etc. |
| `429 Too Many Requests` | Rate limit | Bucket4j dépassé |
| `500 Internal Server Error` | Erreur serveur | Exception non gérée |

---

## 7. Headers obligatoires

| Header | Valeur | Obligatoire |
|---|---|---|
| `Authorization` | `Bearer <accessToken>` | Oui (endpoints protégés) |
| `Content-Type` | `application/json` | Oui (POST/PUT/PATCH) |
| `Accept` | `application/json` | Recommandé |
| `X-Request-ID` | UUID | Optionnel (traçabilité) |

Si `X-Request-ID` est fourni, il est retourné dans `requestId` des réponses.

---

## 8. SSE (Server-Sent Events)

Les notifications temps réel sont disponibles via SSE :

```
GET /api/v1/notifications/stream
Authorization: Bearer <accessToken>
Accept: text/event-stream
```

Format des événements :

```
event: LEAVE_APPROVED
data: {"notificationId":"...","message":"Votre congé a été approuvé","entityId":"..."}

event: EMPLOYEE_BIRTHDAY
data: {"notificationId":"...","message":"Anniversaire de Marie Dupont aujourd'hui"}
```

Voir [../frontend/websocket-events.md](../frontend/websocket-events.md) pour la liste complète des événements.
