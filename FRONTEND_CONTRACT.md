# MENKO RH — Frontend Contract (Phase 3)

> **Document vivant.** Mis à jour à chaque phase.
> Version : `0.3.0` — Phase 3 Documents RH & Compétences
> Date : 2026-05-28

---

## Table des matières

1. [Base URL & Versioning](#1-base-url--versioning)
2. [Format des réponses](#2-format-des-réponses)
3. [Authentification](#3-authentification)
4. [Endpoints Phase 1](#4-endpoints-phase-1)
5. [Endpoints Phase 2](#5-endpoints-phase-2)
6. [Endpoints Phase 3](#6-endpoints-phase-3)
7. [Codes d'erreur](#7-codes-derreur)
8. [RBAC — Rôles & Permissions](#8-rbac--rôles--permissions)
9. [Pagination](#9-pagination)
10. [Headers obligatoires](#10-headers-obligatoires)

---

## 1. Base URL & Versioning

| Environnement | URL |
|---|---|
| Développement local | `http://localhost:8080` |
| Staging | `https://api-staging.menko-rh.com` |
| Production | `https://api.menko-rh.com` |

Tous les endpoints API sont préfixés par `/api/v1/`.

---

## 2. Format des réponses

### Réponse succès

```json
{
  "success": true,
  "message": "Opération réussie",
  "data": { },
  "timestamp": "2025-01-15T10:30:00Z",
  "requestId": "550e8400-e29b-41d4-a716-446655440000"
}
```

### Réponse succès paginée

```json
{
  "success": true,
  "message": "Liste récupérée",
  "data": {
    "content": [],
    "page": 0,
    "size": 20,
    "totalElements": 150,
    "totalPages": 8,
    "first": true,
    "last": false,
    "sort": "createdAt,desc"
  },
  "timestamp": "2025-01-15T10:30:00Z",
  "requestId": "550e8400-e29b-41d4-a716-446655440000"
}
```

### Réponse erreur

```json
{
  "success": false,
  "error": {
    "code": "EMPLOYEE_NOT_FOUND",
    "message": "Employé introuvable",
    "details": [],
    "timestamp": "2025-01-15T10:30:00Z",
    "path": "/api/v1/employees/123",
    "requestId": "550e8400-e29b-41d4-a716-446655440000"
  }
}
```

### Réponse erreur de validation (400)

```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Erreur de validation",
    "details": [
      { "field": "email", "message": "Format email invalide" },
      { "field": "password", "message": "Le mot de passe est obligatoire" }
    ],
    "timestamp": "2025-01-15T10:30:00Z",
    "path": "/api/v1/auth/login",
    "requestId": "550e8400-e29b-41d4-a716-446655440000"
  }
}
```

---

## 3. Authentification

### Flux complet

```
1. POST /api/v1/auth/login          → { accessToken, refreshToken }
2. Utiliser accessToken dans header : Authorization: Bearer <accessToken>
3. Quand accessToken expire (15min) → POST /api/v1/auth/refresh avec refreshToken
4. Obtenir nouveaux accessToken + refreshToken (rotation automatique)
5. POST /api/v1/auth/logout         → révoque le refreshToken actif
```

### Durées des tokens

| Token | Durée | Stockage recommandé |
|---|---|---|
| `accessToken` | 15 minutes | Mémoire (variable JS) |
| `refreshToken` | 7 jours | HttpOnly Cookie ou SecureStorage |

> **Sécurité :** Ne jamais stocker l'`accessToken` dans localStorage.

### Rotation des refresh tokens

À chaque appel à `/refresh`, l'ancien `refreshToken` est révoqué et un nouveau est émis. Si un token déjà révoqué est réutilisé, **toute la famille de tokens est révoquée** (détection de vol) — l'utilisateur devra se reconnecter.

---

## 4. Endpoints Phase 1

### 4.1 Authentification — `/api/v1/auth`

#### POST `/api/v1/auth/login`

Authentification par email/mot de passe.

**Accès :** Public (rate-limité : 20 req/min par IP)

**Request body :**
```json
{
  "email": "admin@menko-rh.com",
  "password": "Admin@Menko2025!"
}
```

**Validations :**
- `email` : format email valide, obligatoire
- `password` : non vide, obligatoire

**Response 200 :**
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "d2f3a1b4c5...",
    "tokenType": "Bearer",
    "expiresIn": 900,
    "user": {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "email": "admin@menko-rh.com",
      "firstName": "Super",
      "lastName": "Admin",
      "fullName": "Super Admin",
      "roles": ["SUPER_ADMIN"],
      "permissions": ["EMPLOYEE_READ", "EMPLOYEE_WRITE"],
      "filialeId": null,
      "active": true
    }
  }
}
```

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Email invalide ou champ manquant |
| 401 | `AUTHENTICATION_FAILED` | Email/mot de passe incorrect |
| 403 | `ACCOUNT_LOCKED` | Compte verrouillé (5 tentatives échouées) |
| 403 | `ACCOUNT_INACTIVE` | Compte désactivé par un admin |
| 429 | `RATE_LIMIT_EXCEEDED` | Trop de tentatives (20 req/min) |

---

#### POST `/api/v1/auth/refresh`

Renouveler les tokens.

**Accès :** Public

**Request body :**
```json
{
  "refreshToken": "d2f3a1b4c5..."
}
```

**Response 200 :**
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "e3g4b2c6d7...",
    "tokenType": "Bearer",
    "expiresIn": 900,
    "user": { }
  }
}
```

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 401 | `TOKEN_EXPIRED` | Refresh token expiré (7 jours dépassés) |
| 401 | `TOKEN_REVOKED` | Token déjà révoqué |
| 401 | `TOKEN_FAMILY_COMPROMISED` | Vol détecté — toute la session révoquée |

---

#### POST `/api/v1/auth/logout`

Déconnexion (révoque le refresh token actif).

**Accès :** Authentifié (`Authorization: Bearer <token>`)

**Request body :**
```json
{
  "refreshToken": "d2f3a1b4c5..."
}
```

**Response 200 :**
```json
{
  "success": true,
  "message": "Déconnexion réussie"
}
```

---

#### POST `/api/v1/auth/logout-all`

Révoque TOUTES les sessions actives de l'utilisateur.

**Accès :** Authentifié

**Request body :** _(vide)_

**Response 200 :**
```json
{
  "success": true,
  "message": "Toutes les sessions ont été révoquées"
}
```

---

#### GET `/api/v1/auth/me`

Profil de l'utilisateur connecté.

**Accès :** Authentifié

**Response 200 :**
```json
{
  "success": true,
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "email": "admin@menko-rh.com",
    "firstName": "Super",
    "lastName": "Admin",
    "fullName": "Super Admin",
    "roles": ["SUPER_ADMIN"],
    "permissions": ["EMPLOYEE_READ", "EMPLOYEE_WRITE", "..."],
    "filialeId": null,
    "active": true,
    "lastLoginAt": "2025-01-15T08:00:00Z",
    "createdAt": "2025-01-01T00:00:00Z"
  }
}
```

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 401 | `UNAUTHORIZED` | Token absent ou expiré |

---

#### PUT `/api/v1/auth/me`

Modifier le profil (prénom, nom) de l'utilisateur connecté.

**Accès :** Authentifié

**Request body :**
```json
{
  "firstName": "Nouveau",
  "lastName": "Nom"
}
```

**Response 200 :** Profil mis à jour (même structure que GET /me)

---

#### PUT `/api/v1/auth/me/password`

Changer le mot de passe.

**Accès :** Authentifié

**Request body :**
```json
{
  "currentPassword": "AncienMdp@2025!",
  "newPassword": "NouveauMdp@2025!",
  "confirmPassword": "NouveauMdp@2025!"
}
```

**Validations :**
- `newPassword` : 8 caractères min, 1 majuscule, 1 chiffre, 1 caractère spécial
- `confirmPassword` : doit correspondre à `newPassword`

**Response 200 :**
```json
{
  "success": true,
  "message": "Mot de passe modifié avec succès"
}
```

---

#### POST `/api/v1/auth/forgot-password`

Demande de réinitialisation de mot de passe.

**Accès :** Public

> **Anti-énumération :** Toujours retourne 200 même si l'email n'existe pas.

**Request body :**
```json
{
  "email": "user@menko-rh.com"
}
```

**Response 200 :**
```json
{
  "success": true,
  "message": "Si cet email est enregistré, un lien de réinitialisation a été envoyé."
}
```

---

#### POST `/api/v1/auth/reset-password`

Réinitialiser le mot de passe avec le token reçu par email.

**Accès :** Public

**Request body :**
```json
{
  "token": "abc123def456...",
  "newPassword": "NouveauMdp@2025!",
  "confirmPassword": "NouveauMdp@2025!"
}
```

**Response 200 :**
```json
{
  "success": true,
  "message": "Mot de passe réinitialisé avec succès"
}
```

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 400 | `INVALID_PASSWORD_RESET_TOKEN` | Token invalide ou déjà utilisé |
| 400 | `TOKEN_EXPIRED` | Token expiré (validité 1h) |

---

### 4.2 Sessions — `/api/v1/sessions`

#### GET `/api/v1/sessions`

Liste des sessions actives de l'utilisateur connecté.

**Accès :** Authentifié

**Response 200 :**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "deviceInfo": "Chrome 120 / Windows",
      "ipAddress": "192.168.1.1",
      "createdAt": "2025-01-15T08:00:00Z",
      "expiresAt": "2025-01-22T08:00:00Z",
      "current": true
    }
  ]
}
```

---

#### DELETE `/api/v1/sessions/{sessionId}`

Révoquer une session spécifique.

**Accès :** Authentifié

**Response 200 :**
```json
{
  "success": true,
  "message": "Session révoquée"
}
```

---

#### GET `/api/v1/sessions/login-history`

Historique des connexions.

**Accès :** Authentifié

**Query params :** `?page=0&size=20`

**Response 200 :** Liste paginée de `LoginHistoryResponse`
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "uuid",
        "ipAddress": "192.168.1.1",
        "userAgent": "Mozilla/5.0...",
        "success": true,
        "failureReason": null,
        "createdAt": "2025-01-15T08:00:00Z"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 45,
    "totalPages": 3
  }
}
```

---

### 4.3 Gestion utilisateurs (Admin) — `/api/v1/admin/users`

#### GET `/api/v1/admin/users`

Liste paginée des utilisateurs.

**Accès :** `ADMIN_RH`, `SUPER_ADMIN`

**Query params :** `?page=0&size=20&search=john&sort=lastName,asc&filialeId=uuid`

**Response 200 :** Liste paginée de `UserResponse`

---

#### POST `/api/v1/admin/users`

Créer un utilisateur.

**Accès :** `ADMIN_RH`, `SUPER_ADMIN`

**Request body :**
```json
{
  "email": "jean.dupont@menko-rh.com",
  "firstName": "Jean",
  "lastName": "Dupont",
  "password": "TempPassword@2025!",
  "filialeId": "uuid-de-la-filiale",
  "roleIds": ["uuid-role"]
}
```

**Response 201 :** `UserResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 409 | `USER_ALREADY_EXISTS` | Email déjà utilisé |

---

#### GET `/api/v1/admin/users/{id}`

Détail d'un utilisateur.

**Accès :** `ADMIN_RH`, `SUPER_ADMIN`

**Response 200 :** `UserResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `USER_NOT_FOUND` | Utilisateur inexistant |

---

#### PUT `/api/v1/admin/users/{id}`

Modifier un utilisateur.

**Accès :** `ADMIN_RH`, `SUPER_ADMIN`

---

#### POST `/api/v1/admin/users/{id}/activate`

Activer un compte.

**Accès :** `ADMIN_RH`, `SUPER_ADMIN`

---

#### POST `/api/v1/admin/users/{id}/deactivate`

Désactiver un compte.

**Accès :** `ADMIN_RH`, `SUPER_ADMIN`

---

#### POST `/api/v1/admin/users/{id}/unlock`

Déverrouiller un compte (après blocage pour tentatives échouées).

**Accès :** `ADMIN_RH`, `SUPER_ADMIN`

---

#### POST `/api/v1/admin/users/{id}/reset-password`

Forcer la réinitialisation du mot de passe (envoie un email).

**Accès :** `ADMIN_RH`, `SUPER_ADMIN`

---

### 4.4 Filiales — `/api/v1/filiales`

#### GET `/api/v1/filiales`

Liste des filiales.

**Accès :** `SUPER_ADMIN`

**Response 200 :**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "nom": "Menko Holding",
      "code": "MHD",
      "active": true,
      "createdAt": "2025-01-01T00:00:00Z"
    }
  ]
}
```

---

#### POST `/api/v1/filiales`

Créer une filiale.

**Accès :** `SUPER_ADMIN`

**Request body :**
```json
{
  "nom": "Nouvelle Filiale",
  "code": "NF",
  "description": "Description optionnelle"
}
```

---

#### GET `/api/v1/filiales/{id}`

Détail d'une filiale.

**Accès :** `SUPER_ADMIN`

---

#### PUT `/api/v1/filiales/{id}`

Modifier une filiale.

**Accès :** `SUPER_ADMIN`

---

#### DELETE `/api/v1/filiales/{id}`

Désactiver une filiale.

**Accès :** `SUPER_ADMIN`

---

### 4.5 Rôles & Permissions — `/api/v1/roles`

#### GET `/api/v1/roles`

Liste des rôles disponibles.

**Accès :** `ADMIN_RH`, `SUPER_ADMIN`

**Response 200 :**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "nom": "ADMIN_RH",
      "description": "Administrateur RH d'une filiale",
      "permissions": [
        { "id": "uuid", "code": "EMPLOYEE_READ", "module": "PERSONNEL" }
      ]
    }
  ]
}
```

---

### 4.6 Audit — `/api/v1/audit`

#### GET `/api/v1/audit/logs`

Journal d'audit.

**Accès :** `AUDITEUR`, `SUPER_ADMIN`

**Query params :** `?page=0&size=20&userId=uuid&entityType=User&action=UPDATE&dateFrom=2025-01-01&dateTo=2025-12-31`

---

### 4.7 MFA — `/api/v1/auth/mfa`

#### POST `/api/v1/auth/mfa/setup`

Initialiser la configuration MFA (TOTP).

**Accès :** Authentifié

**Response 200 :**
```json
{
  "success": true,
  "data": {
    "secret": "JBSWY3DPEHPK3PXP",
    "qrCodeUri": "otpauth://totp/MenkoRH:user@menko.com?secret=...",
    "backupCodes": ["12345678", "87654321", "..."]
  }
}
```

---

#### POST `/api/v1/auth/mfa/verify`

Vérifier et activer le MFA.

**Accès :** Authentifié

**Request body :**
```json
{
  "code": "123456"
}
```

---

#### DELETE `/api/v1/auth/mfa`

Désactiver le MFA.

**Accès :** Authentifié

---

### 4.8 Système — Endpoints publics

| Méthode | URL | Description |
|---|---|---|
| GET | `/actuator/health` | Santé de l'application |
| GET | `/actuator/metrics` | Métriques Prometheus |
| GET | `/swagger-ui/index.html` | Documentation interactive API |
| GET | `/v3/api-docs` | Spec OpenAPI JSON |

---

## 5. Endpoints Phase 2

Base : `/api/v1/filiales/{filialeId}/`

> Toutes les requêtes requièrent `Authorization: Bearer <accessToken>`.
> L'isolation par filiale est appliquée automatiquement côté serveur.

---

### 5.1 Départements — `/api/v1/filiales/{filialeId}/departments`

#### POST `/api/v1/filiales/{filialeId}/departments`

Créer un département dans une filiale.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "nom": "Ressources Humaines",
  "code": "rh",
  "description": "Département RH central",
  "parentId": null
}
```

**Validations :**
- `nom` : obligatoire, 2-100 caractères
- `code` : obligatoire — automatiquement converti en MAJUSCULES
- `parentId` : UUID optionnel (sous-département)

**Response 201 :**
```json
{
  "success": true,
  "message": "Département créé",
  "data": {
    "id": "uuid",
    "filialeId": "uuid",
    "parentId": null,
    "managerUserId": null,
    "nom": "Ressources Humaines",
    "code": "RH",
    "description": "Département RH central",
    "active": true,
    "createdAt": "2026-05-28T10:00:00Z",
    "updatedAt": "2026-05-28T10:00:00Z"
  }
}
```

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 400 | `VALIDATION_ERROR` | `nom` ou `code` manquant |
| 401 | `UNAUTHORIZED` | Token absent ou expiré |
| 403 | `PERMISSION_DENIED` | Rôle insuffisant |

---

#### PUT `/api/v1/filiales/{filialeId}/departments/{id}`

Modifier un département existant.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "nom": "Nouveau nom",
  "description": "Nouvelle description"
}
```

**Response 200 :** `DepartmentResponse` mis à jour

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 400 | `VALIDATION_ERROR` | `nom` manquant |
| 404 | `DEPARTMENT_NOT_FOUND` | Département inexistant |

---

#### GET `/api/v1/filiales/{filialeId}/departments/{id}`

Obtenir un département par ID.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `AUDITEUR`

**Response 200 :** `DepartmentResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `DEPARTMENT_NOT_FOUND` | Département inexistant |

---

#### GET `/api/v1/filiales/{filialeId}/departments`

Lister tous les départements d'une filiale.

**Accès :** Tous les rôles authentifiés

**Query params :**
| Paramètre | Défaut | Description |
|---|---|---|
| `activeOnly` | `false` | Si `true`, retourne uniquement les départements actifs |

**Response 200 :**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "filialeId": "uuid",
      "parentId": null,
      "managerUserId": "uuid",
      "nom": "Ressources Humaines",
      "code": "RH",
      "description": "...",
      "active": true,
      "createdAt": "2026-05-28T10:00:00Z",
      "updatedAt": "2026-05-28T10:00:00Z"
    }
  ]
}
```

---

#### GET `/api/v1/filiales/{filialeId}/departments/{id}/children`

Lister les sous-départements d'un département parent.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `AUDITEUR`

**Response 200 :** Liste de `DepartmentResponse`

---

#### PUT `/api/v1/filiales/{filialeId}/departments/{id}/manager`

Affecter un manager à un département.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "managerUserId": "uuid-de-l-utilisateur-manager"
}
```

**Response 200 :**
```json
{
  "success": true,
  "message": "Manager affecté avec succès"
}
```

---

#### PUT `/api/v1/filiales/{filialeId}/departments/{id}/activate`

Activer un département désactivé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :**
```json
{ "success": true, "message": "Département activé" }
```

---

#### PUT `/api/v1/filiales/{filialeId}/departments/{id}/deactivate`

Désactiver un département.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :**
```json
{ "success": true, "message": "Département désactivé" }
```

---

### 5.2 Postes — `/api/v1/filiales/{filialeId}/positions`

#### POST `/api/v1/filiales/{filialeId}/positions`

Créer un poste.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "departmentId": "uuid-du-département",
  "title": "Développeur Senior",
  "code": "dev-sr",
  "description": "Développeur Spring Boot",
  "responsibilities": "Développement et maintenance des APIs",
  "requiredQualifications": "5 ans d'expérience Java",
  "level": 3,
  "minSalary": 500000,
  "maxSalary": 900000
}
```

**Validations :**
- `departmentId` : obligatoire
- `title` : obligatoire
- `code` : obligatoire — automatiquement converti en MAJUSCULES
- `level` : entier 1-10
- `minSalary`, `maxSalary` : décimaux positifs, optionnels

**Response 201 :**
```json
{
  "success": true,
  "message": "Poste créé",
  "data": {
    "id": "uuid",
    "filialeId": "uuid",
    "departmentId": "uuid",
    "title": "Développeur Senior",
    "code": "DEV-SR",
    "description": "Développeur Spring Boot",
    "responsibilities": "...",
    "requiredQualifications": "...",
    "level": 3,
    "minSalary": 500000,
    "maxSalary": 900000,
    "active": true,
    "createdAt": "2026-05-28T10:00:00Z",
    "updatedAt": "2026-05-28T10:00:00Z"
  }
}
```

---

#### PUT `/api/v1/filiales/{filialeId}/positions/{id}`

Modifier un poste. Le `code` et le `departmentId` ne sont pas modifiables via cet endpoint.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "title": "Nouveau titre",
  "description": "Nouvelle description",
  "responsibilities": "...",
  "requiredQualifications": "...",
  "level": 4,
  "minSalary": 600000,
  "maxSalary": 1000000
}
```

**Response 200 :** `PositionResponse` mis à jour

---

#### GET `/api/v1/filiales/{filialeId}/positions/{id}`

Obtenir un poste par ID.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `AUDITEUR`

**Response 200 :** `PositionResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `POSITION_NOT_FOUND` | Poste inexistant |

---

#### GET `/api/v1/filiales/{filialeId}/positions`

Lister les postes. Peut filtrer par département.

**Accès :** Tous les rôles authentifiés

**Query params :**
| Paramètre | Défaut | Description |
|---|---|---|
| `departmentId` | _(aucun)_ | Filtrer par département (UUID) |
| `activeOnly` | `false` | Si `true`, postes actifs uniquement |

**Response 200 :** Liste de `PositionResponse`

---

#### PUT `/api/v1/filiales/{filialeId}/positions/{id}/activate`

Activer un poste.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `{ "success": true, "message": "Poste activé" }`

---

#### PUT `/api/v1/filiales/{filialeId}/positions/{id}/deactivate`

Désactiver un poste.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `{ "success": true, "message": "Poste désactivé" }`

---

### 5.3 Employés — `/api/v1/filiales/{filialeId}/employees`

#### POST `/api/v1/filiales/{filialeId}/employees`

Créer un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "userId": "uuid-compte-utilisateur",
  "departmentId": "uuid",
  "positionId": "uuid",
  "managerId": null,
  "firstName": "Ismael",
  "lastName": "Koné",
  "dateOfBirth": "1995-06-15",
  "gender": "MALE",
  "nationality": "Camerounaise",
  "nationalId": "CM-123456789",
  "cnpsNumber": "CNPS-001",
  "professionalEmail": "ismael.kone@menko.cm",
  "personalEmail": "ismael@gmail.com",
  "phonePrimary": "+237670000001",
  "phoneSecondary": null,
  "address": "12 Rue Eto'o",
  "city": "Yaoundé",
  "country": "Cameroun",
  "hireDate": "2024-01-01",
  "contractType": "CDI",
  "contractStartDate": "2024-01-01",
  "contractEndDate": null,
  "probationEndDate": null
}
```

**Validations :**
- `firstName`, `lastName`, `professionalEmail`, `phonePrimary`, `hireDate`, `contractType`, `contractStartDate` : obligatoires
- `gender` : `MALE` | `FEMALE` | `OTHER`
- `contractType` : `CDI` | `CDD` | `STAGE` | `CONSULTANT`
- `contractEndDate` : obligatoire si `contractType = CDD`
- `probationEndDate` : si renseigné → statut initial `PROBATION`, sinon `ACTIVE`

**Response 201 :**
```json
{
  "success": true,
  "message": "Employé créé",
  "data": {
    "id": "uuid",
    "userId": "uuid",
    "filialeId": "uuid",
    "departmentId": "uuid",
    "positionId": "uuid",
    "managerId": null,
    "employeeNumber": "MKD-2026-0001",
    "firstName": "Ismael",
    "lastName": "Koné",
    "fullName": "Ismael Koné",
    "dateOfBirth": "1995-06-15",
    "gender": "MALE",
    "nationality": "Camerounaise",
    "nationalId": "CM-123456789",
    "cnpsNumber": "CNPS-001",
    "professionalEmail": "ismael.kone@menko.cm",
    "personalEmail": "ismael@gmail.com",
    "phonePrimary": "+237670000001",
    "phoneSecondary": null,
    "address": "12 Rue Eto'o",
    "city": "Yaoundé",
    "country": "Cameroun",
    "hireDate": "2024-01-01",
    "contractType": "CDI",
    "contractStartDate": "2024-01-01",
    "contractEndDate": null,
    "probationEndDate": null,
    "employmentStatus": "ACTIVE",
    "terminationDate": null,
    "terminationReason": null,
    "photoUrl": null,
    "createdAt": "2026-05-28T10:00:00Z",
    "updatedAt": "2026-05-28T10:00:00Z"
  }
}
```

**Règles métier :**
- `employeeNumber` : généré automatiquement selon le format configuré par filiale (ex: `MKD-2026-0001`)
- `employmentStatus` initial : `PROBATION` si `probationEndDate` fourni, sinon `ACTIVE`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Champ obligatoire manquant |
| 400 | `INVALID_CONTRACT` | CDD sans date de fin |

---

#### PUT `/api/v1/filiales/{filialeId}/employees/{id}`

Modifier les informations personnelles d'un employé (pas le contrat, pas le statut).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "firstName": "Ismael",
  "lastName": "Koné",
  "dateOfBirth": "1995-06-15",
  "gender": "MALE",
  "nationality": "Camerounaise",
  "nationalId": "CM-123456789",
  "cnpsNumber": null,
  "personalEmail": "ismael@gmail.com",
  "phonePrimary": "+237670000001",
  "phoneSecondary": null,
  "address": "12 Rue Eto'o",
  "city": "Yaoundé",
  "country": "Cameroun"
}
```

**Response 200 :** `EmployeeResponse` mis à jour

---

#### GET `/api/v1/filiales/{filialeId}/employees/{id}`

Obtenir un employé par ID.

**Accès :** Tous les rôles authentifiés

**Response 200 :** `EmployeeResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `EMPLOYEE_NOT_FOUND` | Employé inexistant |

---

#### GET `/api/v1/filiales/{filialeId}/employees`

Lister les employés d'une filiale (paginé, avec filtres).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `AUDITEUR`

**Query params :**
| Paramètre | Défaut | Description |
|---|---|---|
| `departmentId` | _(aucun)_ | Filtrer par département |
| `positionId` | _(aucun)_ | Filtrer par poste |
| `status` | _(aucun)_ | `ACTIVE` \| `PROBATION` \| `SUSPENDED` \| `ON_LEAVE` \| `TERMINATED` \| `RESIGNED` |
| `contractType` | _(aucun)_ | `CDI` \| `CDD` \| `STAGE` \| `CONSULTANT` |
| `search` | _(aucun)_ | Recherche full-text (nom, prénom, matricule, email) |
| `page` | `0` | Numéro de page |
| `size` | `20` | Éléments par page |
| `sort` | `lastName,asc` | Champ et direction |

**Response 200 (paginée) :**
```json
{
  "success": true,
  "data": {
    "content": [ /* EmployeeResponse[] */ ],
    "page": 0,
    "size": 20,
    "totalElements": 48,
    "totalPages": 3,
    "first": true,
    "last": false,
    "sort": "lastName,asc"
  }
}
```

---

#### DELETE `/api/v1/filiales/{filialeId}/employees/{id}`

Supprimer définitivement un employé (opération irréversible).

**Accès :** `SUPER_ADMIN` uniquement

**Response 200 :** `{ "success": true, "message": "Employé supprimé" }`

---

#### POST `/api/v1/filiales/{filialeId}/employees/{id}/promote`

Promouvoir un employé (nouveau poste et/ou nouveau département).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`

**Request body :**
```json
{
  "newPositionId": "uuid-nouveau-poste",
  "newDepartmentId": null
}
```

**Response 200 :** `CareerHistoryResponse` avec `changeType: "PROMOTION"`

---

#### POST `/api/v1/filiales/{filialeId}/employees/{id}/transfer`

Muter un employé vers une autre filiale.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "newFilialeId": "uuid",
  "newDepartmentId": "uuid",
  "newPositionId": "uuid"
}
```

**Response 200 :** `CareerHistoryResponse` avec `changeType: "TRANSFER"`

---

#### POST `/api/v1/filiales/{filialeId}/employees/{id}/change-contract`

Modifier le type de contrat d'un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "newContractType": "CDD",
  "newEndDate": "2027-12-31"
}
```

**Validations :**
- `newEndDate` obligatoire si `newContractType = CDD`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 400 | `INVALID_CONTRACT` | CDD sans date de fin |

**Response 200 :** `CareerHistoryResponse` avec `changeType: "CONTRACT_CHANGE"`

---

#### POST `/api/v1/filiales/{filialeId}/employees/{id}/suspend`

Suspendre un employé (statut → `SUSPENDED`).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`

**Request body :** _(vide)_

**Response 200 :** `CareerHistoryResponse` avec `employmentStatusTo: "SUSPENDED"`

---

#### POST `/api/v1/filiales/{filialeId}/employees/{id}/on-leave`

Mettre un employé en congé (statut → `ON_LEAVE`).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :** _(vide)_

**Response 200 :** `CareerHistoryResponse` avec `employmentStatusTo: "ON_LEAVE"`

---

#### POST `/api/v1/filiales/{filialeId}/employees/{id}/return-from-leave`

Retour de congé (statut → `ACTIVE`).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :** _(vide)_

**Response 200 :** `CareerHistoryResponse` avec `employmentStatusTo: "ACTIVE"`

---

#### POST `/api/v1/filiales/{filialeId}/employees/{id}/end-probation`

Terminer la période d'essai (statut `PROBATION` → `ACTIVE`).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :** _(vide)_

**Response 200 :** `CareerHistoryResponse` avec `employmentStatusTo: "ACTIVE"`

---

#### POST `/api/v1/filiales/{filialeId}/employees/{id}/terminate`

Mettre fin au contrat d'un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`

**Request body :**
```json
{
  "terminationDate": "2026-06-30",
  "terminationReason": "Faute grave — vol de matériel",
  "changeType": "TERMINATION"
}
```

**Valeurs possibles de `changeType` :**
| Valeur | Signification | Statut résultant |
|---|---|---|
| `TERMINATION` | Licenciement | `TERMINATED` |
| `RESIGNATION` | Démission | `RESIGNED` |

**Response 200 :** `CareerHistoryResponse`

---

#### GET `/api/v1/filiales/{filialeId}/employees/{id}/career-history`

Consulter l'historique de carrière complet d'un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

**Response 200 :**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "employeeId": "uuid",
      "changeType": "HIRE",
      "effectiveDate": "2024-01-01",
      "filialeFromId": null,
      "departmentFromId": null,
      "positionFromId": null,
      "contractTypeFrom": null,
      "employmentStatusFrom": null,
      "salaryFrom": null,
      "filialeToId": "uuid",
      "departmentToId": "uuid",
      "positionToId": "uuid",
      "contractTypeTo": "CDI",
      "employmentStatusTo": "ACTIVE",
      "salaryTo": null,
      "notes": null,
      "approvedBy": "uuid",
      "createdAt": "2024-01-01T08:00:00Z"
    }
  ]
}
```

**Valeurs possibles de `changeType` :**
`HIRE` | `TRANSFER` | `PROMOTION` | `DEMOTION` | `STATUS_CHANGE` | `CONTRACT_CHANGE` | `DEPARTMENT_CHANGE` | `TERMINATION` | `RESIGNATION`

---

### 5.4 Contacts d'urgence — `.../employees/{employeeId}/emergency-contacts`

Base URL complète : `/api/v1/filiales/{filialeId}/employees/{employeeId}/emergency-contacts`

#### POST

Ajouter un contact d'urgence.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "name": "Mama Koné",
  "relationship": "Mère",
  "phonePrimary": "+237670000002",
  "phoneSecondary": null,
  "email": "mama@mail.cm",
  "primary": true
}
```

**Validations :**
- `name`, `relationship`, `phonePrimary` : obligatoires
- Si `primary: true` → l'ancien contact principal est automatiquement déclassé

**Response 201 :**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "employeeId": "uuid",
    "name": "Mama Koné",
    "relationship": "Mère",
    "phonePrimary": "+237670000002",
    "phoneSecondary": null,
    "email": "mama@mail.cm",
    "primary": true,
    "createdAt": "2026-05-28T10:00:00Z",
    "updatedAt": "2026-05-28T10:00:00Z"
  }
}
```

---

#### PUT `/{id}`

Modifier un contact d'urgence.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :** mêmes champs que POST sauf `primary` (utiliser `/{id}/primary` pour changer le principal)

**Response 200 :** `EmergencyContactResponse` mis à jour

---

#### GET

Lister les contacts d'urgence d'un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `MANAGER`

**Response 200 :** Liste de `EmergencyContactResponse`

---

#### PUT `/{id}/primary`

Définir un contact comme contact principal. L'ancien principal est automatiquement remplacé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :** _(vide)_

**Response 200 :** `{ "success": true, "message": "Contact principal défini" }`

---

#### DELETE `/{id}`

Supprimer un contact d'urgence.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `{ "success": true, "message": "Contact d'urgence supprimé" }`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `EMERGENCY_CONTACT_NOT_FOUND` | Contact inexistant |

---

### 5.5 Comptes bancaires — `.../employees/{employeeId}/bank-accounts`

Base URL complète : `/api/v1/filiales/{filialeId}/employees/{employeeId}/bank-accounts`

> **Sécurité :** Les données bancaires sont chiffrées au repos (AES-256). Seuls `SUPER_ADMIN` et `ADMIN_RH` y accèdent.

#### POST

Ajouter un compte bancaire.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "bankName": "Afriland First Bank",
  "accountHolderName": "Ismael Koné",
  "accountNumber": "123456789",
  "iban": "CM21 1234 5678 9012 3456 7890 123",
  "swiftCode": "AFRILAND",
  "bankBranch": "Agence Centre Yaoundé",
  "primary": true
}
```

**Validations :**
- `bankName`, `accountHolderName`, `accountNumber` : obligatoires
- `iban`, `swiftCode`, `bankBranch` : optionnels
- Si `primary: true` → l'ancien compte principal est automatiquement déclassé

**Response 201 :**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "employeeId": "uuid",
    "bankName": "Afriland First Bank",
    "accountHolderName": "Ismael Koné",
    "accountNumber": "123456789",
    "iban": "CM21 1234 5678 9012 3456 7890 123",
    "swiftCode": "AFRILAND",
    "bankBranch": "Agence Centre Yaoundé",
    "primary": true,
    "active": true,
    "createdAt": "2026-05-28T10:00:00Z",
    "updatedAt": "2026-05-28T10:00:00Z"
  }
}
```

---

#### PUT `/{id}`

Modifier un compte bancaire.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :** mêmes champs sans `primary`

**Response 200 :** `BankAccountResponse` mis à jour

---

#### GET

Lister les comptes bancaires d'un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** Liste de `BankAccountResponse`

---

#### PUT `/{id}/primary`

Définir un compte comme compte principal de virements.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :** _(vide)_

**Response 200 :** `{ "success": true, "message": "Compte principal défini" }`

---

#### PUT `/{id}/deactivate`

Désactiver un compte bancaire (sans le supprimer — conservation de l'historique).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `{ "success": true, "message": "Compte bancaire désactivé" }`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `BANK_ACCOUNT_NOT_FOUND` | Compte inexistant |

---

## 6. Endpoints Phase 3

> Modules : Documents RH (Module 3) et Compétences (Module 4).
> Toutes les requêtes requièrent `Authorization: Bearer <accessToken>`.

---

### 6.1 Catégories de documents — `/api/v1/documents/categories`

#### GET `/api/v1/documents/categories`

Liste toutes les catégories de documents disponibles (référentiel global).

**Accès :** Tout utilisateur authentifié

**Response 200 :**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "code": "CONTRACT",
      "label": "Contrat de travail",
      "description": "Contrats et avenants",
      "requiresSensitiveRole": false
    },
    {
      "id": "uuid",
      "code": "CNPS",
      "label": "Affiliation CNPS",
      "description": "Documents CNPS et sécurité sociale",
      "requiresSensitiveRole": true
    }
  ]
}
```

**Catégories disponibles :**
| Code | Label | `requiresSensitiveRole` |
|---|---|---|
| `CONTRACT` | Contrat de travail | false |
| `DIPLOMA` | Diplôme et certifications | false |
| `CV` | Curriculum Vitae | false |
| `CNPS` | Affiliation CNPS | **true** |
| `CERTIFICATE` | Certificats divers | false |
| `SANCTION` | Document disciplinaire | **true** |
| `MEDICAL` | Document médical | **true** |
| `ID_CARD` | Pièce d'identité | false |
| `OTHER` | Autre document | false |

> **Note `requiresSensitiveRole` :** Les catégories marquées `true` nécessitent le rôle `SUPER_ADMIN` ou `ADMIN_RH`. Les rôles `MANAGER` et `RESPONSABLE_FILIALE` ne voient PAS ces documents.

---

### 6.2 Documents employé — `/api/v1/filiales/{filialeId}/employees/{employeeId}/documents`

#### POST `/api/v1/filiales/{filialeId}/employees/{employeeId}/documents`

Uploader un document pour un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

> **Format :** `multipart/form-data` (pas `application/json`)

**Champs multipart :**
| Champ | Type | Obligatoire | Description |
|---|---|---|---|
| `file` | Fichier binaire | Oui | Le fichier à uploader |
| `categoryId` | UUID (string) | Oui | ID de la catégorie |
| `description` | string | Non | Note descriptive |

**Contraintes fichier :**
- Taille max : **10 Mo**
- Types autorisés : `application/pdf`, `application/vnd.openxmlformats-officedocument.wordprocessingml.document`, `image/jpeg`, `image/png`
- Si un document de la même catégorie existe déjà → nouvelle version créée automatiquement, ancienne désactivée

**Exemple requête (fetch) :**
```javascript
const form = new FormData();
form.append("file", fileInput.files[0]);
form.append("categoryId", "uuid-categorie");
form.append("description", "Contrat CDI signé le 01/01/2026");

fetch(`/api/v1/filiales/${filialeId}/employees/${employeeId}/documents`, {
  method: "POST",
  headers: { "Authorization": `Bearer ${accessToken}` },
  body: form   // Ne pas définir Content-Type manuellement
});
```

**Response 201 :**
```json
{
  "success": true,
  "message": "Document uploadé avec succès",
  "data": {
    "id": "uuid",
    "employeeId": "uuid",
    "categoryId": "uuid",
    "fileName": "contrat_cdi_2026.pdf",
    "contentType": "application/pdf",
    "fileSize": 245760,
    "version": 1,
    "isActive": true,
    "description": "Contrat CDI signé le 01/01/2026",
    "uploadedBy": "uuid-user-rh",
    "uploadedAt": "2026-05-28T10:00:00Z",
    "createdAt": "2026-05-28T10:00:00Z"
  }
}
```

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 400 | `DOCUMENT_UPLOAD_FAILED` | Fichier > 10 Mo ou type MIME non autorisé |
| 404 | `EMPLOYEE_NOT_FOUND` | Employé introuvable ou hors filiale |
| 404 | `DOCUMENT_CATEGORY_NOT_FOUND` | Catégorie introuvable |
| 403 | `PERMISSION_DENIED` | Rôle insuffisant |

---

#### GET `/api/v1/filiales/{filialeId}/employees/{employeeId}/documents`

Lister les documents d'un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `MANAGER`

**Query params :**
| Paramètre | Défaut | Description |
|---|---|---|
| `categoryId` | _(aucun)_ | Filtrer par catégorie (UUID) |
| `activeOnly` | `true` | Si `false`, inclut les documents archivés |

**Response 200 :** Liste de `DocumentResponse` (même structure que le 201 ci-dessus)

---

#### GET `/api/v1/filiales/{filialeId}/employees/{employeeId}/documents/{documentId}`

Détail d'un document.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `MANAGER`

**Response 200 :** `DocumentResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `DOCUMENT_NOT_FOUND` | Document introuvable ou appartenant à un autre employé |

---

#### GET `/api/v1/filiales/{filialeId}/employees/{employeeId}/documents/{documentId}/download`

Télécharger le fichier binaire d'un document.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`

> **Format de réponse :** Binaire brut (pas d'enveloppe JSON). Les headers HTTP indiquent le type et le nom du fichier.

**Response headers :**
```
Content-Type: application/pdf
Content-Disposition: attachment; filename="contrat_cdi_2026.pdf"
Content-Length: 245760
```

**Response body :** Octets bruts du fichier

**Exemple d'utilisation :**
```javascript
const resp = await fetch(url, { headers: { "Authorization": `Bearer ${token}` } });
const blob = await resp.blob();
const link = document.createElement("a");
link.href = URL.createObjectURL(blob);
link.download = resp.headers.get("Content-Disposition").split("filename=")[1].replace(/"/g, "");
link.click();
```

---

#### DELETE `/api/v1/filiales/{filialeId}/employees/{employeeId}/documents/{documentId}`

Archiver un document (soft delete — `isActive` passe à `false`, fichier conservé).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :**
```json
{ "success": true, "message": "Document archivé" }
```

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `DOCUMENT_NOT_FOUND` | Document introuvable |
| 403 | `PERMISSION_DENIED` | Rôle insuffisant |

---

### 6.3 Référentiel compétences — `/api/v1/skills`

#### GET `/api/v1/skills/categories`

Lister les catégories de compétences.

**Accès :** Tout utilisateur authentifié

**Query params :**
| Paramètre | Défaut | Description |
|---|---|---|
| `activeOnly` | `true` | Si `false`, inclut les catégories inactives |

**Response 200 :**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "code": "DEV",
      "label": "Développement logiciel",
      "type": "TECHNICAL",
      "description": "Compétences techniques de développement",
      "active": true
    }
  ]
}
```

**Valeurs de `type` :** `TECHNICAL` | `MANAGERIAL` | `TRANSVERSAL`

---

#### POST `/api/v1/skills/categories`

Créer une catégorie de compétences.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "code": "dev",
  "label": "Développement logiciel",
  "type": "TECHNICAL",
  "description": "Compétences techniques de développement"
}
```

**Validations :**
- `code` : obligatoire — automatiquement converti en MAJUSCULES. Doit être unique.
- `label` : obligatoire
- `type` : obligatoire — `TECHNICAL` | `MANAGERIAL` | `TRANSVERSAL`

**Response 201 :** `SkillCategoryResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 409 | `DUPLICATE_SKILL` | Code de catégorie déjà utilisé |
| 400 | `VALIDATION_ERROR` | Champ obligatoire manquant |

---

#### GET `/api/v1/skills`

Lister les compétences (paginé, avec filtres multi-critères).

**Accès :** Tout utilisateur authentifié

**Query params :**
| Paramètre | Défaut | Description |
|---|---|---|
| `categoryId` | _(aucun)_ | Filtrer par catégorie (UUID) |
| `type` | _(aucun)_ | `TECHNICAL` \| `MANAGERIAL` \| `TRANSVERSAL` |
| `activeOnly` | `true` | Si `false`, inclut les compétences inactives |
| `search` | _(aucun)_ | Recherche sur le libellé (contient) |
| `page` | `0` | Numéro de page |
| `size` | `20` | Taille de page |

**Response 200 (paginée) :**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": "uuid",
        "categoryId": "uuid",
        "code": "JAVA",
        "label": "Java",
        "description": "Langage Java SE/EE",
        "active": true,
        "createdAt": "2026-05-28T10:00:00Z"
      }
    ],
    "page": 0,
    "size": 20,
    "totalElements": 42,
    "totalPages": 3,
    "first": true,
    "last": false,
    "sort": "createdAt,desc"
  }
}
```

---

#### GET `/api/v1/skills/{id}`

Détail d'une compétence.

**Accès :** Tout utilisateur authentifié

**Response 200 :** `SkillResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `SKILL_NOT_FOUND` | Compétence introuvable |

---

#### POST `/api/v1/skills`

Créer une compétence dans une catégorie.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "categoryId": "uuid-categorie",
  "code": "spring_boot",
  "label": "Spring Boot",
  "description": "Framework Spring Boot 3.x"
}
```

**Validations :**
- `categoryId` : obligatoire, doit exister
- `code` : obligatoire — automatiquement converti en MAJUSCULES. Doit être unique globalement.
- `label` : obligatoire

**Response 201 :** `SkillResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `SKILL_CATEGORY_NOT_FOUND` | Catégorie introuvable |
| 409 | `DUPLICATE_SKILL` | Code de compétence déjà utilisé |

---

#### PUT `/api/v1/skills/{id}`

Modifier le libellé, la description ou l'état d'une compétence.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "label": "Spring Boot 3.x",
  "description": "Framework Spring Boot version 3 (Java 21)",
  "active": true
}
```

> Le `code` et le `categoryId` ne sont **pas modifiables** via cet endpoint.

**Response 200 :** `SkillResponse` mis à jour

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `SKILL_NOT_FOUND` | Compétence introuvable |

---

### 6.4 Compétences requises par poste — `/api/v1/filiales/{filialeId}/positions/{positionId}/required-skills`

#### GET `/api/v1/filiales/{filialeId}/positions/{positionId}/required-skills`

Obtenir la liste des compétences requises pour un poste avec leur niveau minimum attendu.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `MANAGER`

**Response 200 :**
```json
{
  "success": true,
  "data": [
    {
      "positionId": "uuid",
      "skillId": "uuid",
      "requiredLevel": 3
    },
    {
      "positionId": "uuid",
      "skillId": "uuid",
      "requiredLevel": 4
    }
  ]
}
```

---

#### PUT `/api/v1/filiales/{filialeId}/positions/{positionId}/required-skills`

Définir les compétences requises d'un poste. **Remplace entièrement** la liste existante.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "skills": [
    { "skillId": "uuid-java",       "requiredLevel": 3 },
    { "skillId": "uuid-spring",     "requiredLevel": 4 },
    { "skillId": "uuid-management", "requiredLevel": 2 }
  ]
}
```

**Validations :**
- `requiredLevel` : entier entre 1 et 5 (1=Débutant, 5=Expert)
- `skillId` : doit exister dans le référentiel

**Response 200 :**
```json
{ "success": true, "message": "Compétences requises définies" }
```

> **Comportement :** Si `skills` est une liste vide `[]`, supprime toutes les compétences requises du poste.

---

### 6.5 Compétences employé — `/api/v1/filiales/{filialeId}/employees/{employeeId}/skills`

#### GET `/api/v1/filiales/{filialeId}/employees/{employeeId}/skills`

Lister les compétences acquises d'un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `MANAGER`

**Response 200 :**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "employeeId": "uuid",
      "skillId": "uuid",
      "currentLevel": 3,
      "levelLabel": "Confirmé",
      "notes": "Certifié Oracle Java SE 11",
      "validatedBy": "uuid-manager",
      "validatedAt": "2026-03-15T10:00:00Z",
      "createdAt": "2026-01-10T10:00:00Z",
      "updatedAt": "2026-03-15T10:00:00Z"
    }
  ]
}
```

**Correspondance `levelLabel` :**
| `currentLevel` | `levelLabel` |
|---|---|
| 1 | Débutant |
| 2 | Intermédiaire |
| 3 | Confirmé |
| 4 | Avancé |
| 5 | Expert |

---

#### POST `/api/v1/filiales/{filialeId}/employees/{employeeId}/skills`

Ajouter une compétence à un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "skillId": "uuid-java",
  "currentLevel": 3,
  "notes": "Certifié Oracle Java SE 11"
}
```

**Validations :**
- `skillId` : obligatoire, doit exister dans le référentiel
- `currentLevel` : entier entre 1 et 5, obligatoire
- `notes` : optionnel

**Response 201 :** `EmployeeSkillResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `EMPLOYEE_NOT_FOUND` | Employé introuvable ou hors filiale |
| 404 | `SKILL_NOT_FOUND` | Compétence introuvable |
| 409 | `DUPLICATE_SKILL` | L'employé possède déjà cette compétence |

---

#### PUT `/api/v1/filiales/{filialeId}/employees/{employeeId}/skills/{skillEntryId}`

Modifier le niveau ou les notes d'une compétence d'un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

> `{skillEntryId}` est l'ID de l'entrée employé-compétence (champ `id` dans la liste), **pas** l'ID de la compétence.

**Request body :**
```json
{
  "currentLevel": 4,
  "notes": "Montée en compétence — projet migration Spring 3.x"
}
```

**Validations :**
- `currentLevel` : entier entre 1 et 5, obligatoire

**Response 200 :** `EmployeeSkillResponse` mis à jour

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `EMPLOYEE_SKILL_NOT_FOUND` | Entrée compétence introuvable |

---

#### DELETE `/api/v1/filiales/{filialeId}/employees/{employeeId}/skills/{skillEntryId}`

Retirer une compétence d'un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :**
```json
{ "success": true, "message": "Compétence retirée" }
```

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `EMPLOYEE_SKILL_NOT_FOUND` | Entrée compétence introuvable |

---

#### GET `/api/v1/filiales/{filialeId}/employees/{employeeId}/skills/gap-analysis`

Analyse d'écart : compétences requises par un poste vs compétences acquises par l'employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `MANAGER`

**Query params :**
| Paramètre | Obligatoire | Description |
|---|---|---|
| `positionId` | Oui | UUID du poste de référence |

**Response 200 :**
```json
{
  "success": true,
  "data": {
    "employeeId": "uuid",
    "positionId": "uuid",
    "coveragePercent": 66.7,
    "totalRequired": 3,
    "met": 2,
    "items": [
      {
        "skillId": "uuid-java",
        "skillCode": "JAVA",
        "skillLabel": "Java",
        "requiredLevel": 3,
        "currentLevel": 3,
        "gap": 0,
        "acquired": true,
        "status": "OK"
      },
      {
        "skillId": "uuid-spring",
        "skillCode": "SPRING",
        "skillLabel": "Spring Boot",
        "requiredLevel": 4,
        "currentLevel": 2,
        "gap": 2,
        "acquired": true,
        "status": "INSUFFISANT"
      },
      {
        "skillId": "uuid-docker",
        "skillCode": "DOCKER",
        "skillLabel": "Docker",
        "requiredLevel": 3,
        "currentLevel": 0,
        "gap": 3,
        "acquired": false,
        "status": "MANQUANT"
      }
    ]
  }
}
```

**Sémantique des champs :**
| Champ | Description |
|---|---|
| `coveragePercent` | % de compétences requises dont le `currentLevel >= requiredLevel` |
| `totalRequired` | Nombre de compétences requises par le poste |
| `met` | Nombre de compétences dont le niveau est atteint |
| `gap` | `requiredLevel - currentLevel` (0 si acquis au niveau requis) |
| `status` | `OK` = niveau atteint ; `INSUFFISANT` = compétence présente mais niveau insuffisant ; `MANQUANT` = compétence absente |

---

## 7. Codes d'erreur

| Code | HTTP | Description |
|---|---|---|
| `VALIDATION_ERROR` | 400 | Erreur de validation des champs |
| `INVALID_CONTRACT` | 400 | Contrat CDD sans date de fin |
| `AUTHENTICATION_FAILED` | 401 | Email ou mot de passe incorrect |
| `UNAUTHORIZED` | 401 | Token absent, invalide ou expiré |
| `TOKEN_EXPIRED` | 401 | Token expiré |
| `TOKEN_REVOKED` | 401 | Token révoqué |
| `TOKEN_FAMILY_COMPROMISED` | 401 | Vol de session détecté |
| `INVALID_PASSWORD_RESET_TOKEN` | 400 | Token de réinitialisation invalide |
| `ACCOUNT_LOCKED` | 403 | Compte verrouillé |
| `ACCOUNT_INACTIVE` | 403 | Compte inactif |
| `PERMISSION_DENIED` | 403 | Droits insuffisants |
| `USER_NOT_FOUND` | 404 | Utilisateur introuvable |
| `FILIALE_NOT_FOUND` | 404 | Filiale introuvable |
| `DEPARTMENT_NOT_FOUND` | 404 | Département introuvable |
| `POSITION_NOT_FOUND` | 404 | Poste introuvable |
| `EMPLOYEE_NOT_FOUND` | 404 | Employé introuvable |
| `EMERGENCY_CONTACT_NOT_FOUND` | 404 | Contact d'urgence introuvable |
| `BANK_ACCOUNT_NOT_FOUND` | 404 | Compte bancaire introuvable |
| `DOCUMENT_NOT_FOUND` | 404 | Document introuvable |
| `DOCUMENT_CATEGORY_NOT_FOUND` | 404 | Catégorie de document introuvable |
| `SKILL_NOT_FOUND` | 404 | Compétence introuvable |
| `SKILL_CATEGORY_NOT_FOUND` | 404 | Catégorie de compétence introuvable |
| `EMPLOYEE_SKILL_NOT_FOUND` | 404 | Compétence employé introuvable |
| `USER_ALREADY_EXISTS` | 409 | Email déjà enregistré |
| `DUPLICATE_SKILL` | 409 | Code déjà utilisé (catégorie/compétence) ou compétence déjà assignée à cet employé |
| `DOCUMENT_UPLOAD_FAILED` | 400 | Fichier > 10 Mo ou type MIME non autorisé |
| `RATE_LIMIT_EXCEEDED` | 429 | Trop de requêtes |
| `INTERNAL_ERROR` | 500 | Erreur serveur interne |

---

## 8. RBAC — Rôles & Permissions

### Hiérarchie des rôles

| Rôle | Description | Scope |
|---|---|---|
| `SUPER_ADMIN` | Accès total toutes filiales | Global |
| `ADMIN_RH` | Gestion RH d'une filiale | Filiale |
| `RESPONSABLE_FILIALE` | Lecture étendue + validations | Filiale |
| `DIRECTION` | Tableaux de bord + rapports | Filiale |
| `MANAGER` | Gestion équipe directe uniquement | Équipe |
| `AUDITEUR` | Lecture seule + logs | Global/Filiale |
| `EMPLOYE` | Données personnelles uniquement | Soi-même |

### Matrice accès Phase 1

| Endpoint | `EMPLOYE` | `MANAGER` | `ADMIN_RH` | `SUPER_ADMIN` |
|---|---|---|---|---|
| POST /auth/login | ✅ | ✅ | ✅ | ✅ |
| GET /auth/me | ✅ | ✅ | ✅ | ✅ |
| GET /admin/users | ❌ | ❌ | ✅ | ✅ |
| POST /admin/users | ❌ | ❌ | ✅ | ✅ |
| GET /filiales | ❌ | ❌ | ❌ | ✅ |
| GET /audit/logs | ❌ | ❌ | ❌ | ✅ |

### Matrice accès Phase 3 — Documents

| Endpoint | `MANAGER` | `RESPONSABLE_FILIALE` | `ADMIN_RH` | `SUPER_ADMIN` |
|---|---|---|---|---|
| GET /documents/categories | ✅ | ✅ | ✅ | ✅ |
| POST …/documents (upload) | ❌ | ❌ | ✅ | ✅ |
| GET …/documents (liste) | ✅ | ✅ | ✅ | ✅ |
| GET …/documents/{id} (détail) | ✅ | ✅ | ✅ | ✅ |
| GET …/documents/{id}/download | ❌ | ✅ | ✅ | ✅ |
| DELETE …/documents/{id} (archive) | ❌ | ❌ | ✅ | ✅ |

> Les catégories avec `requiresSensitiveRole: true` (CNPS, SANCTION, MEDICAL) : seuls `ADMIN_RH` et `SUPER_ADMIN` peuvent uploader et télécharger ces documents.

### Matrice accès Phase 3 — Compétences

| Endpoint | `EMPLOYE` | `MANAGER` | `RESPONSABLE_FILIALE` | `ADMIN_RH` | `SUPER_ADMIN` |
|---|---|---|---|---|---|
| GET /skills/categories | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /skills/categories | ❌ | ❌ | ❌ | ✅ | ✅ |
| GET /skills | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET /skills/{id} | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST /skills | ❌ | ❌ | ❌ | ✅ | ✅ |
| PUT /skills/{id} | ❌ | ❌ | ❌ | ✅ | ✅ |
| GET …/positions/{id}/required-skills | ❌ | ✅ | ✅ | ✅ | ✅ |
| PUT …/positions/{id}/required-skills | ❌ | ❌ | ❌ | ✅ | ✅ |
| GET …/employees/{id}/skills | ❌ | ✅ | ✅ | ✅ | ✅ |
| POST …/employees/{id}/skills | ❌ | ❌ | ❌ | ✅ | ✅ |
| PUT …/employees/{id}/skills/{entry} | ❌ | ❌ | ❌ | ✅ | ✅ |
| DELETE …/employees/{id}/skills/{entry} | ❌ | ❌ | ❌ | ✅ | ✅ |
| GET …/employees/{id}/skills/gap-analysis | ❌ | ✅ | ✅ | ✅ | ✅ |

### Isolation multi-filiale

- `SUPER_ADMIN` voit toutes les filiales
- Tous les autres rôles sont isolés à leur filiale (`filialeId` du token JWT)
- Toute requête cross-filiale retourne 403

---

## 9. Pagination

### Paramètres de requête

| Paramètre | Défaut | Description |
|---|---|---|
| `page` | `0` | Numéro de page (base 0) |
| `size` | `20` | Éléments par page (max 100) |
| `sort` | `createdAt,desc` | Champ et direction |

### Exemple

```
GET /api/v1/admin/users?page=0&size=20&sort=lastName,asc&search=dupont
```

---

## 10. Headers obligatoires

### Requêtes authentifiées

```
Authorization: Bearer <accessToken>
Content-Type: application/json
Accept: application/json
```

### Header de traçabilité (optionnel)

```
X-Request-Id: <uuid-généré-côté-client>
```

Si absent, le serveur en génère un automatiquement. La valeur est toujours retournée dans la réponse et dans le champ `requestId` du body.

---

*Voir `docs/frontend/auth-guide.md` pour le flux d'authentification détaillé.*
*Voir `docs/frontend/error-codes.md` pour les messages d'erreur complets.*
