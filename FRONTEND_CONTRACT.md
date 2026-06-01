# MENKO RH — Frontend Contract (Phase 9)

> **Document vivant.** Mis à jour à chaque phase.
> Version : `0.9.0` — Phase 9 Audit Export, Paie (Module 19), Bulk CSV, Catalogue événements
> Date : 2026-06-01

---

## Table des matières

1. [Base URL & Versioning](#1-base-url--versioning)
2. [Format des réponses](#2-format-des-réponses)
3. [Authentification](#3-authentification)
4. [Endpoints Phase 1](#4-endpoints-phase-1)
5. [Endpoints Phase 2](#5-endpoints-phase-2)
6. [Endpoints Phase 3](#6-endpoints-phase-3)
7. [Endpoints Phase 4](#7-endpoints-phase-4)
8. [Endpoints Phase 5](#8-endpoints-phase-5)
9. [Endpoints Phase 6](#9-endpoints-phase-6)
10. [Endpoints Phase 7](#10-endpoints-phase-7)
11. [Endpoints Phase 8](#11-endpoints-phase-8)
12. [Endpoints Phase 9](#12-endpoints-phase-9)
13. [Codes d'erreur](#13-codes-derreur)
14. [RBAC — Rôles & Permissions](#14-rbac--rôles--permissions)
15. [Pagination](#15-pagination)
16. [Headers obligatoires](#16-headers-obligatoires)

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

## 7. Endpoints Phase 4

> Module Congés, Absences & Pointage — Tous les endpoints nécessitent `Authorization: Bearer <token>`.

---

### 7.1 Types de congés

**Base URL :** `/api/v1/leave-types`

#### GET `/api/v1/leave-types`

Lister les types de congés (référentiel global).

**Accès :** Tout utilisateur authentifié

**Query params :**
| Paramètre | Défaut | Description |
|---|---|---|
| `activeOnly` | `true` | `true` = types actifs uniquement |

**Response 200 :**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "code": "CONGE_ANNUEL",
      "label": "Congé annuel",
      "paid": true,
      "requiresMedicalCertificate": false,
      "maxDaysPerYear": 30,
      "defaultDays": 30,
      "active": true
    }
  ]
}
```

---

#### GET `/api/v1/leave-types/{id}`

Détail d'un type de congé.

**Accès :** Tout utilisateur authentifié

**Response 200 :** `LeaveTypeResponse` (voir schéma ci-dessus)

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `LEAVE_TYPE_NOT_FOUND` | Type de congé introuvable |

---

#### POST `/api/v1/leave-types`

Créer un type de congé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "code": "MALADIE",
  "label": "Congé maladie",
  "paid": false,
  "requiresMedicalCertificate": true,
  "maxDaysPerYear": 90,
  "defaultDays": 0
}
```

**Validations :**
- `code` : non vide, unique
- `label` : non vide
- `maxDaysPerYear` : >= 0 (null = illimité)
- `defaultDays` : >= 0

**Response 201 :** `LeaveTypeResponse` créé

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Champs invalides |

---

#### PUT `/api/v1/leave-types/{id}`

Modifier un type de congé (ne modifie pas le code).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "label": "Congé maladie",
  "paid": false,
  "requiresMedicalCertificate": true,
  "maxDaysPerYear": 90,
  "defaultDays": 0,
  "active": true
}
```

**Response 200 :** `LeaveTypeResponse` mis à jour

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `LEAVE_TYPE_NOT_FOUND` | Type de congé introuvable |

---

### 7.2 Jours fériés

**Base URL :** `/api/v1/holidays`

#### GET `/api/v1/holidays`

Lister les jours fériés d'une année. Retourne les jours globaux + ceux de la filiale si `filialeId` est précisé.

**Accès :** Tout utilisateur authentifié

**Query params :**
| Paramètre | Obligatoire | Description |
|---|---|---|
| `year` | Oui | Année (ex: `2025`) |
| `filialeId` | Non | UUID filiale — si absent, retourne uniquement les jours globaux |

**Response 200 :**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "filialeId": null,
      "date": "2025-01-01",
      "label": "Jour de l'An",
      "recurring": true,
      "active": true
    }
  ]
}
```

> `filialeId: null` = jour férié global (toutes filiales).

---

#### GET `/api/v1/holidays/range`

Lister les jours fériés sur une plage de dates.

**Accès :** Tout utilisateur authentifié

**Query params :**
| Paramètre | Obligatoire | Description |
|---|---|---|
| `from` | Oui | Date de début `YYYY-MM-DD` |
| `to` | Oui | Date de fin `YYYY-MM-DD` |
| `filialeId` | Non | UUID filiale |

**Response 200 :** Liste de `HolidayResponse`

---

#### GET `/api/v1/holidays/{id}`

Détail d'un jour férié.

**Accès :** Tout utilisateur authentifié

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `HOLIDAY_NOT_FOUND` | Jour férié introuvable |

---

#### POST `/api/v1/holidays`

Créer un jour férié.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "filialeId": null,
  "date": "2025-08-07",
  "label": "Fête nationale",
  "recurring": true
}
```

> `filialeId: null` = jour férié global.

**Validations :**
- `date` : obligatoire, format `YYYY-MM-DD`
- `label` : non vide

**Response 201 :** `HolidayResponse` créé

---

#### PUT `/api/v1/holidays/{id}`

Modifier un jour férié (pas la date, pas la filiale).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "label": "Fête nationale de la Côte d'Ivoire",
  "recurring": true,
  "active": true
}
```

**Response 200 :** `HolidayResponse` mis à jour

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `HOLIDAY_NOT_FOUND` | Jour férié introuvable |

---

### 7.3 Congés & Absences

**Base URL :** `/api/v1/filiales/{filialeId}/leaves`

> Toutes les routes sont isolées par `filialeId`. Un utilisateur ne peut accéder qu'aux données de sa filiale (sauf `SUPER_ADMIN`).

#### POST `/api/v1/filiales/{filialeId}/leaves`

Soumettre une demande de congé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `MANAGER`, `EMPLOYE`

**Request body :**
```json
{
  "employeeId": "uuid-employe",
  "leaveTypeId": "uuid-type",
  "startDate": "2025-08-01",
  "endDate": "2025-08-10",
  "halfDay": false,
  "halfDayPeriod": null,
  "reason": "Vacances d'été",
  "attachmentPath": null
}
```

**Validations :**
- `employeeId`, `leaveTypeId`, `startDate`, `endDate` : obligatoires
- `startDate` <= `endDate`
- `halfDayPeriod` : `MORNING` ou `AFTERNOON` (obligatoire si `halfDay: true`)

**Response 201 :** `LeaveRequestResponse`

```json
{
  "id": "uuid",
  "employeeId": "uuid",
  "filialeId": "uuid",
  "leaveTypeId": "uuid",
  "startDate": "2025-08-01",
  "endDate": "2025-08-10",
  "daysCount": 8,
  "halfDay": false,
  "halfDayPeriod": null,
  "reason": "Vacances d'été",
  "status": "PENDING_MANAGER",
  "managerId": null,
  "managerComment": null,
  "managerValidatedAt": null,
  "rhId": null,
  "rhComment": null,
  "rhValidatedAt": null,
  "attachmentPath": null,
  "createdBy": "uuid",
  "createdAt": "2025-07-01T09:00:00Z",
  "updatedAt": "2025-07-01T09:00:00Z"
}
```

**Statuts possibles (`status`) :**
| Valeur | Description |
|---|---|
| `PENDING_MANAGER` | En attente de validation manager |
| `MANAGER_APPROVED` | Validé par le manager, en attente RH |
| `MANAGER_REJECTED` | Refusé par le manager |
| `RH_APPROVED` | Validé par les RH |
| `RH_REJECTED` | Refusé par les RH |
| `CANCELLED` | Annulé par l'employé |

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `LEAVE_TYPE_NOT_FOUND` | Type de congé introuvable |
| 404 | `EMPLOYEE_NOT_FOUND` | Employé introuvable |
| 422 | `INSUFFICIENT_LEAVE_BALANCE` | Solde insuffisant |
| 422 | `LEAVE_REQUEST_OVERLAP` | Chevauchement avec une demande existante |

---

#### DELETE `/api/v1/filiales/{filialeId}/leaves/{id}`

Annuler une demande de congé (état `CANCELLED`). Uniquement possible sur une demande au statut `PENDING_MANAGER`.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `EMPLOYE` (propre demande uniquement)

**Response 200 :**
```json
{ "success": true, "message": "Demande annulée" }
```

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `LEAVE_REQUEST_NOT_FOUND` | Demande introuvable |

---

#### GET `/api/v1/filiales/{filialeId}/leaves/{id}`

Détail d'une demande de congé.

**Accès :** Tout utilisateur authentifié (filtré par filiale)

**Response 200 :** `LeaveRequestResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `LEAVE_REQUEST_NOT_FOUND` | Demande introuvable |

---

#### GET `/api/v1/filiales/{filialeId}/leaves`

Lister les demandes de congés de la filiale (paginé).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

**Query params :**
| Paramètre | Obligatoire | Description |
|---|---|---|
| `status` | Non | Filtre par statut (voir enum ci-dessus) |
| `dateFrom` | Non | Filtre date début `YYYY-MM-DD` |
| `dateTo` | Non | Filtre date fin `YYYY-MM-DD` |
| `page` | Non | `0` par défaut |
| `size` | Non | `20` par défaut |

**Response 200 :** Liste paginée de `LeaveRequestResponse`

---

#### GET `/api/v1/filiales/{filialeId}/leaves/employees/{employeeId}`

Lister les demandes de congés d'un employé.

**Accès :** Tout utilisateur authentifié (filtré par filiale)

**Query params :** `status`, `dateFrom`, `dateTo`, `page`, `size` (mêmes que ci-dessus)

**Response 200 :** Liste paginée de `LeaveRequestResponse`

---

#### GET `/api/v1/filiales/{filialeId}/leaves/pending/manager`

Demandes en attente de validation pour le manager connecté (équipe directe).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `MANAGER`

**Query params :** `page`, `size`

**Response 200 :** Liste paginée de `LeaveRequestResponse` avec `status: PENDING_MANAGER`

---

#### POST `/api/v1/filiales/{filialeId}/leaves/{id}/manager-approve`

Approbation manager d'une demande. Passe le statut à `MANAGER_APPROVED`.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `MANAGER`

**Request body :**
```json
{ "comment": "Approuvé — bon été !" }
```

**Response 200 :** `LeaveRequestResponse` mis à jour

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `LEAVE_REQUEST_NOT_FOUND` | Demande introuvable |

---

#### POST `/api/v1/filiales/{filialeId}/leaves/{id}/manager-reject`

Refus manager. Passe le statut à `MANAGER_REJECTED`.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `MANAGER`

**Request body :**
```json
{ "comment": "Période non disponible — forte activité." }
```

**Response 200 :** `LeaveRequestResponse` mis à jour

---

#### POST `/api/v1/filiales/{filialeId}/leaves/{id}/rh-approve`

Approbation RH finale. Passe le statut à `RH_APPROVED` et déduit les jours du solde.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{ "comment": "Validé." }
```

**Response 200 :** `LeaveRequestResponse` mis à jour

---

#### POST `/api/v1/filiales/{filialeId}/leaves/{id}/rh-reject`

Refus RH. Passe le statut à `RH_REJECTED`.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{ "comment": "Dossier incomplet." }
```

**Response 200 :** `LeaveRequestResponse` mis à jour

---

#### GET `/api/v1/filiales/{filialeId}/leaves/balances/{employeeId}`

Soldes de congés d'un employé pour une année.

**Accès :** Tout utilisateur authentifié

**Query params :**
| Paramètre | Obligatoire | Description |
|---|---|---|
| `year` | Oui | Année (ex: `2025`) |

**Response 200 :**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "employeeId": "uuid",
      "leaveTypeId": "uuid",
      "year": 2025,
      "totalDays": 30.0,
      "usedDays": 8.0,
      "pendingDays": 5.0,
      "remainingDays": 17.0,
      "updatedAt": "2025-08-10T12:00:00Z"
    }
  ]
}
```

> `remainingDays = totalDays - usedDays - pendingDays`

---

#### GET `/api/v1/filiales/{filialeId}/leaves/balances/{employeeId}/leave-type/{leaveTypeId}`

Solde d'un type de congé spécifique pour un employé.

**Accès :** Tout utilisateur authentifié

**Query params :** `year` (obligatoire)

**Response 200 :** `LeaveBalanceResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `LEAVE_BALANCE_NOT_FOUND` | Solde introuvable pour cet employé/type/année |

---

#### POST `/api/v1/filiales/{filialeId}/leaves/balances/credit`

Créditer manuellement des jours de congé à un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "employeeId": "uuid",
  "leaveTypeId": "uuid",
  "year": 2025,
  "days": 5.0
}
```

**Response 200 :** `LeaveBalanceResponse` mis à jour

---

### 7.4 Pointage & Présence

**Base URL :** `/api/v1/filiales/{filialeId}/timesheets` et `/api/v1/filiales/{filialeId}/overtime`

#### POST `/api/v1/filiales/{filialeId}/timesheets/check-in`

Enregistrer une entrée (pointage matin).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `MANAGER`, `EMPLOYE`

**Request body :**
```json
{
  "employeeId": "uuid",
  "checkIn": "2025-08-01T08:02:00"
}
```

**Response 201 :** `TimesheetResponse`

```json
{
  "id": "uuid",
  "employeeId": "uuid",
  "filialeId": "uuid",
  "date": "2025-08-01",
  "checkIn": "2025-08-01T08:02:00",
  "checkOut": null,
  "plannedCheckIn": null,
  "plannedCheckOut": null,
  "breakDurationMinutes": null,
  "workedMinutes": null,
  "lateMinutes": 2,
  "overtimeMinutes": null,
  "status": "PRESENT",
  "leaveRequestId": null,
  "notes": null,
  "validatedBy": null,
  "validatedAt": null,
  "createdAt": "2025-08-01T08:02:00Z",
  "updatedAt": "2025-08-01T08:02:00Z"
}
```

**Statuts possibles (`status`) :**
| Valeur | Description |
|---|---|
| `PRESENT` | Présent |
| `ABSENT` | Absent non justifié |
| `ON_LEAVE` | En congé (lié à une `leaveRequestId`) |
| `HALF_DAY` | Demi-journée |
| `LATE` | Présent avec retard |
| `HOLIDAY` | Jour férié |

---

#### POST `/api/v1/filiales/{filialeId}/timesheets/check-out`

Enregistrer une sortie.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `MANAGER`, `EMPLOYE`

**Request body :**
```json
{
  "employeeId": "uuid",
  "date": "2025-08-01",
  "checkOut": "2025-08-01T17:30:00"
}
```

**Response 200 :** `TimesheetResponse` mis à jour (avec `workedMinutes` calculés)

---

#### PUT `/api/v1/filiales/{filialeId}/timesheets/admin`

Saisie ou correction manuelle d'une feuille de temps (admin RH uniquement).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "employeeId": "uuid",
  "date": "2025-08-01",
  "checkIn": "2025-08-01T08:00:00",
  "checkOut": "2025-08-01T17:00:00",
  "status": "PRESENT",
  "leaveRequestId": null,
  "notes": "Correction suite à erreur de pointage"
}
```

**Response 200 :** `TimesheetResponse`

---

#### GET `/api/v1/filiales/{filialeId}/timesheets/employees/{employeeId}/date/{date}`

Feuille de temps d'un employé pour une date précise.

**Accès :** Tout utilisateur authentifié

**Exemple :** `GET /api/v1/filiales/{id}/timesheets/employees/{empId}/date/2025-08-01`

**Response 200 :** `TimesheetResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `TIMESHEET_NOT_FOUND` | Pointage introuvable |

---

#### GET `/api/v1/filiales/{filialeId}/timesheets/employees/{employeeId}`

Historique de pointage d'un employé (paginé).

**Accès :** Tout utilisateur authentifié

**Query params :**
| Paramètre | Description |
|---|---|
| `status` | Filtre par statut |
| `dateFrom` | Date début `YYYY-MM-DD` |
| `dateTo` | Date fin `YYYY-MM-DD` |
| `page` / `size` | Pagination |

**Response 200 :** Liste paginée de `TimesheetResponse`

---

#### GET `/api/v1/filiales/{filialeId}/timesheets`

Toutes les feuilles de temps de la filiale (paginé).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

**Query params :** `status`, `dateFrom`, `dateTo`, `employeeId`, `page`, `size`

**Response 200 :** Liste paginée de `TimesheetResponse`

---

#### POST `/api/v1/filiales/{filialeId}/overtime`

Soumettre une demande d'heures supplémentaires.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `MANAGER`, `EMPLOYE`

**Request body :**
```json
{
  "employeeId": "uuid",
  "date": "2025-08-01",
  "plannedHours": 2.5,
  "reason": "Clôture de mois"
}
```

**Response 201 :** `OvertimeRequestResponse`

```json
{
  "id": "uuid",
  "employeeId": "uuid",
  "filialeId": "uuid",
  "date": "2025-08-01",
  "plannedHours": 2.5,
  "actualHours": null,
  "reason": "Clôture de mois",
  "status": "PENDING",
  "managerId": null,
  "managerComment": null,
  "validatedAt": null,
  "createdBy": "uuid",
  "createdAt": "2025-08-01T18:00:00Z",
  "updatedAt": "2025-08-01T18:00:00Z"
}
```

**Statuts possibles (`status`) :**
| Valeur | Description |
|---|---|
| `PENDING` | En attente de validation |
| `APPROVED` | Approuvé (avec `actualHours`) |
| `REJECTED` | Refusé |

---

#### GET `/api/v1/filiales/{filialeId}/overtime/{id}`

Détail d'une demande d'heures supplémentaires.

**Accès :** Tout utilisateur authentifié

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `OVERTIME_REQUEST_NOT_FOUND` | Demande introuvable |

---

#### GET `/api/v1/filiales/{filialeId}/overtime`

Lister les demandes d'heures supplémentaires de la filiale.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`

**Query params :** `status`, `page`, `size`

**Response 200 :** Liste paginée de `OvertimeRequestResponse`

---

#### POST `/api/v1/filiales/{filialeId}/overtime/{id}/approve`

Approuver une demande d'heures supplémentaires.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `MANAGER`

**Request body :**
```json
{
  "actualHours": 2.0,
  "comment": "Validé — travail de nuit confirmé."
}
```

**Response 200 :** `OvertimeRequestResponse` avec `status: APPROVED`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `OVERTIME_REQUEST_NOT_FOUND` | Demande introuvable |

---

#### POST `/api/v1/filiales/{filialeId}/overtime/{id}/reject`

Refuser une demande d'heures supplémentaires.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `MANAGER`

**Request body :**
```json
{ "comment": "Non autorisé." }
```

**Response 200 :** `OvertimeRequestResponse` avec `status: REJECTED`

---

## 8. Endpoints Phase 5

> Évaluations, Formations & Discipline  
> Tous les endpoints filiale sont préfixés : `/api/v1/filiales/{filialeId}/`

---

### 8.1 Modèles d'évaluation — `/api/v1/filiales/{filialeId}/evaluation-templates`

#### POST `/api/v1/filiales/{filialeId}/evaluation-templates`

Créer un modèle d'évaluation.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "name": "Évaluation annuelle manager",
  "description": "Grille d'évaluation pour les managers",
  "type": "ANNUAL"
}
```

**Validations :**
- `name` : obligatoire, max 150 caractères
- `type` : enum `EvaluationType` — `ANNUAL`, `SEMI_ANNUAL`, `PROBATION`, `ON_DEMAND`

**Response 201 :** `EvaluationTemplateResponse`

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "name": "Évaluation annuelle manager",
    "type": "ANNUAL",
    "filialeId": "uuid",
    "active": true,
    "criteria": [],
    "createdAt": "2026-01-01T00:00:00Z",
    "updatedAt": "2026-01-01T00:00:00Z"
  }
}
```

---

#### PUT `/api/v1/filiales/{filialeId}/evaluation-templates/{id}`

Modifier un modèle d'évaluation (nom et description uniquement).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "name": "Nouveau nom",
  "description": "Nouvelle description"
}
```

**Response 200 :** `EvaluationTemplateResponse` mis à jour

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `EVALUATION_TEMPLATE_NOT_FOUND` | Modèle introuvable |

---

#### GET `/api/v1/filiales/{filialeId}/evaluation-templates/{id}`

Obtenir un modèle par ID.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`

**Response 200 :** `EvaluationTemplateResponse`

---

#### GET `/api/v1/filiales/{filialeId}/evaluation-templates`

Lister les modèles de la filiale (paginé).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`

**Query params :** `page`, `size`

**Response 200 :** Liste paginée de `EvaluationTemplateResponse`

---

#### GET `/api/v1/filiales/{filialeId}/evaluation-templates/active`

Lister les modèles actifs (non paginé).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`

**Response 200 :**
```json
{
  "success": true,
  "data": [ { "id": "uuid", "name": "...", "type": "ANNUAL", "active": true, "criteria": [] } ]
}
```

---

#### DELETE `/api/v1/filiales/{filialeId}/evaluation-templates/{id}/deactivate`

Désactiver un modèle.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `{ "success": true, "message": "Modèle désactivé" }`

---

#### POST `/api/v1/filiales/{filialeId}/evaluation-templates/{id}/criteria`

Ajouter un critère à un modèle.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "name": "Qualité du travail",
  "description": "Précision et qualité des livrables",
  "weight": 0.30,
  "maxScore": 10
}
```

**Validations :**
- `weight` : entre 0.01 et 1.00 (BigDecimal)
- `maxScore` : entre 1 et 100 (int)

**Response 201 :** `EvaluationTemplateResponse` avec le critère ajouté

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `EVALUATION_TEMPLATE_NOT_FOUND` | Modèle introuvable |

---

#### DELETE `/api/v1/filiales/{filialeId}/evaluation-templates/{id}/criteria/{criteriaId}`

Supprimer un critère d'un modèle.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `{ "success": true, "message": "Critère supprimé" }`

---

### 8.2 Évaluations — `/api/v1/filiales/{filialeId}/evaluations`

#### POST `/api/v1/filiales/{filialeId}/evaluations`

Créer une évaluation.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `MANAGER`

**Request body :**
```json
{
  "templateId": "uuid",
  "employeeId": "uuid",
  "evaluatorId": "uuid",
  "type": "ANNUAL",
  "periodStart": "2026-01-01",
  "periodEnd": "2026-12-31"
}
```

**Response 201 :** `EvaluationResponse`

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "employeeId": "uuid",
    "templateId": "uuid",
    "filialeId": "uuid",
    "evaluatorId": "uuid",
    "periodStart": "2026-01-01",
    "periodEnd": "2026-12-31",
    "type": "ANNUAL",
    "status": "DRAFT",
    "overallScore": null,
    "managerComment": null,
    "rhComment": null,
    "scores": [],
    "submittedAt": null,
    "managerValidatedAt": null,
    "rhValidatedAt": null,
    "createdAt": "2026-01-01T00:00:00Z",
    "updatedAt": "2026-01-01T00:00:00Z"
  }
}
```

---

#### POST `/api/v1/filiales/{filialeId}/evaluations/{id}/submit-scores`

Soumettre les notes d'une évaluation.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `MANAGER`

**Request body :**
```json
{
  "scores": [
    { "criteriaId": "uuid", "score": 8.5, "comment": "Excellent travail" },
    { "criteriaId": "uuid", "score": 7.0, "comment": "" }
  ],
  "generalComment": "Bonne performance globale"
}
```

**Validations :**
- `scores` : liste non vide obligatoire
- `score` : >= 0 (BigDecimal)

**Response 200 :** `EvaluationResponse` avec statut `IN_PROGRESS`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `EVALUATION_NOT_FOUND` | Évaluation introuvable |
| 409 | `EVALUATION_ALREADY_COMPLETED` | Évaluation déjà terminée |
| 422 | `INVALID_EVALUATION_STATUS_TRANSITION` | Transition de statut invalide |

---

#### POST `/api/v1/filiales/{filialeId}/evaluations/{id}/validate-manager`

Validation manager d'une évaluation.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `MANAGER`

**Request body :** _(optionnel)_
```json
{ "comment": "Approuvé par le manager." }
```

**Response 200 :** `EvaluationResponse` avec statut `MANAGER_REVIEW`

---

#### POST `/api/v1/filiales/{filialeId}/evaluations/{id}/validate-rh`

Validation RH d'une évaluation.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :** _(optionnel)_
```json
{ "comment": "Validation RH confirmée." }
```

**Response 200 :** `EvaluationResponse` avec statut `RH_REVIEW`

---

#### POST `/api/v1/filiales/{filialeId}/evaluations/{id}/complete`

Clôturer une évaluation.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `EvaluationResponse` avec statut `COMPLETED`

---

#### GET `/api/v1/filiales/{filialeId}/evaluations/{id}`

Obtenir une évaluation par ID.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`

**Response 200 :** `EvaluationResponse`

---

#### GET `/api/v1/filiales/{filialeId}/evaluations`

Lister les évaluations de la filiale (paginé).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`

**Query params :** `type`, `status`, `dateFrom`, `dateTo`, `page`, `size`

**Response 200 :** Liste paginée de `EvaluationResponse`

---

#### GET `/api/v1/filiales/{filialeId}/evaluations/employees/{employeeId}`

Lister les évaluations d'un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`

**Query params :** `page`, `size`

**Response 200 :** Liste paginée de `EvaluationResponse`

---

#### GET `/api/v1/filiales/{filialeId}/evaluations/pending`

Lister les évaluations en attente pour l'utilisateur connecté (évaluateur).

**Accès :** Authentifié (rôle quelconque)

**Response 200 :** Liste paginée de `EvaluationResponse` avec statut `DRAFT` ou `IN_PROGRESS`

---

#### GET `/api/v1/filiales/{filialeId}/evaluations/{id}/scores`

Obtenir les notes d'une évaluation.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`

**Response 200 :**
```json
{
  "success": true,
  "data": [
    {
      "id": "uuid",
      "evaluationId": "uuid",
      "criteriaId": "uuid",
      "score": 8.5,
      "comment": "Excellent travail"
    }
  ]
}
```

---

### 8.3 Objectifs — `/api/v1/filiales/{filialeId}/objectives`

#### POST `/api/v1/filiales/{filialeId}/objectives`

Créer un objectif pour un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `MANAGER`

**Request body :**
```json
{
  "employeeId": "uuid",
  "evaluationId": "uuid",
  "title": "Augmenter le taux de satisfaction client",
  "description": "Passer de 80% à 90% d'ici fin d'année",
  "dueDate": "2026-12-31",
  "targetValue": 90
}
```

**Validations :**
- `title` : obligatoire, max 200 caractères
- `dueDate` : obligatoire

**Response 201 :** `ObjectiveResponse`

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "employeeId": "uuid",
    "filialeId": "uuid",
    "title": "Augmenter le taux de satisfaction client",
    "description": "...",
    "targetDate": "2026-12-31",
    "status": "PENDING",
    "createdBy": "uuid",
    "progressHistory": [],
    "managerValidatedAt": null,
    "createdAt": "2026-01-01T00:00:00Z",
    "updatedAt": "2026-01-01T00:00:00Z"
  }
}
```

---

#### PUT `/api/v1/filiales/{filialeId}/objectives/{id}`

Modifier un objectif.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `MANAGER`

**Request body :**
```json
{
  "title": "Nouveau titre",
  "description": "Nouvelle description",
  "dueDate": "2026-11-30",
  "targetValue": 85
}
```

**Response 200 :** `ObjectiveResponse` mis à jour

---

#### GET `/api/v1/filiales/{filialeId}/objectives/{id}`

Obtenir un objectif par ID.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`

**Response 200 :** `ObjectiveResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `OBJECTIVE_NOT_FOUND` | Objectif introuvable |

---

#### GET `/api/v1/filiales/{filialeId}/objectives/employees/{employeeId}`

Lister les objectifs d'un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`

**Query params :** `status` (optionnel — `PENDING`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`), `page`, `size`

**Response 200 :** Liste paginée de `ObjectiveResponse`

---

#### GET `/api/v1/filiales/{filialeId}/objectives/by-evaluation/{evaluationId}`

Lister les objectifs liés à une évaluation.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`

**Response 200 :** Liste de `ObjectiveResponse`

---

#### POST `/api/v1/filiales/{filialeId}/objectives/{id}/progress`

Enregistrer une progression sur un objectif.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `MANAGER`, `EMPLOYE`

**Request body :**
```json
{
  "progressValue": 65,
  "comment": "Taux atteint à mi-parcours"
}
```

**Validations :**
- `progressValue` : entre 0 et 100 (int)

**Response 201 :** `ObjectiveProgressResponse`

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "objectiveId": "uuid",
    "note": "Taux atteint à mi-parcours",
    "progressPct": 65,
    "notedBy": "uuid",
    "notedAt": "2026-06-15T10:00:00Z"
  }
}
```

---

#### GET `/api/v1/filiales/{filialeId}/objectives/{id}/progress`

Historique de progression d'un objectif.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`

**Response 200 :** Liste de `ObjectiveProgressResponse`

---

#### POST `/api/v1/filiales/{filialeId}/objectives/{id}/complete`

Marquer un objectif comme atteint.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `MANAGER`

**Response 200 :** `ObjectiveResponse` avec `status: COMPLETED`

---

#### POST `/api/v1/filiales/{filialeId}/objectives/{id}/cancel`

Annuler un objectif.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `ObjectiveResponse` avec `status: CANCELLED`

---

### 8.4 Catalogue formations — `/api/v1/filiales/{filialeId}/training-catalog`

#### POST `/api/v1/filiales/{filialeId}/training-catalog`

Créer une formation dans le catalogue.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "title": "Excel avancé",
  "description": "Maîtrise des tableaux croisés dynamiques",
  "type": "INTERNAL",
  "durationHours": 16,
  "cost": 150000.00,
  "provider": "Menko Digitech"
}
```

**Validations :**
- `title` : obligatoire, max 200 caractères
- `type` : enum `TrainingType` — `INTERNAL`, `EXTERNAL`, `E_LEARNING`, `CERTIFICATION`

**Response 201 :** `TrainingCatalogResponse`

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "title": "Excel avancé",
    "description": "...",
    "type": "INTERNAL",
    "durationHours": 16,
    "cost": 150000.00,
    "provider": "Menko Digitech",
    "filialeId": "uuid",
    "active": true,
    "createdAt": "2026-01-01T00:00:00Z",
    "updatedAt": "2026-01-01T00:00:00Z"
  }
}
```

---

#### PUT `/api/v1/filiales/{filialeId}/training-catalog/{id}`

Modifier une formation du catalogue.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `TrainingCatalogResponse` mis à jour

---

#### GET `/api/v1/filiales/{filialeId}/training-catalog/{id}`

Obtenir une formation par ID.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `EMPLOYE`

**Response 200 :** `TrainingCatalogResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `TRAINING_CATALOG_NOT_FOUND` | Formation introuvable |

---

#### GET `/api/v1/filiales/{filialeId}/training-catalog`

Lister le catalogue de la filiale.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `EMPLOYE`

**Query params :** `type` (optionnel), `page`, `size`

**Response 200 :** Liste paginée de `TrainingCatalogResponse`

---

#### DELETE `/api/v1/filiales/{filialeId}/training-catalog/{id}/deactivate`

Désactiver une formation.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `{ "success": true, "message": "Formation désactivée" }`

---

#### POST `/api/v1/filiales/{filialeId}/training-catalog/{id}/activate`

Réactiver une formation.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `{ "success": true, "message": "Formation activée" }`

---

### 8.5 Sessions de formation — `/api/v1/filiales/{filialeId}/training-sessions`

#### POST `/api/v1/filiales/{filialeId}/training-sessions`

Créer une session de formation.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "catalogId": "uuid",
  "startDate": "2026-03-10",
  "endDate": "2026-03-11",
  "location": "Salle de formation A",
  "maxParticipants": 15
}
```

**Response 201 :** `TrainingSessionResponse`

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "catalogId": "uuid",
    "startDate": "2026-03-10",
    "endDate": "2026-03-11",
    "location": "Salle de formation A",
    "maxParticipants": 15,
    "status": "PLANNED",
    "createdAt": "2026-01-01T00:00:00Z",
    "updatedAt": "2026-01-01T00:00:00Z"
  }
}
```

---

#### PUT `/api/v1/filiales/{filialeId}/training-sessions/{id}`

Modifier une session.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `TrainingSessionResponse` mis à jour

---

#### GET `/api/v1/filiales/{filialeId}/training-sessions/{id}`

Obtenir une session par ID.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `EMPLOYE`

**Response 200 :** `TrainingSessionResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `TRAINING_SESSION_NOT_FOUND` | Session introuvable |

---

#### GET `/api/v1/filiales/{filialeId}/training-sessions`

Lister les sessions par catalogue.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `EMPLOYE`

**Query params :** `catalogId` (obligatoire), `status` (optionnel — `PLANNED`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`), `page`, `size`

**Response 200 :** Liste paginée de `TrainingSessionResponse`

---

#### GET `/api/v1/filiales/{filialeId}/training-sessions/upcoming`

Lister les prochaines sessions (date future).

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `EMPLOYE`

**Response 200 :** Liste paginée de `TrainingSessionResponse`

---

#### DELETE `/api/v1/filiales/{filialeId}/training-sessions/{id}/cancel`

Annuler une session.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `{ "success": true, "message": "Session annulée" }`

---

### 8.6 Inscriptions formations — `/api/v1/filiales/{filialeId}/training-enrollments`

#### POST `/api/v1/filiales/{filialeId}/training-enrollments`

Inscrire un employé à une session.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `MANAGER`

**Request body :**
```json
{
  "sessionId": "uuid",
  "employeeId": "uuid"
}
```

**Response 201 :** `TrainingEnrollmentResponse`

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "sessionId": "uuid",
    "employeeId": "uuid",
    "status": "ENROLLED",
    "completionDate": null,
    "score": null,
    "createdAt": "2026-01-01T00:00:00Z",
    "updatedAt": "2026-01-01T00:00:00Z"
  }
}
```

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `TRAINING_SESSION_NOT_FOUND` | Session introuvable |
| 409 | `ENROLLMENT_ALREADY_EXISTS` | Employé déjà inscrit à cette session |
| 422 | `TRAINING_SESSION_FULL` | Capacité maximale atteinte |

---

#### POST `/api/v1/filiales/{filialeId}/training-enrollments/{id}/complete`

Marquer une inscription comme complétée.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "completionDate": "2026-03-11",
  "score": 85.5
}
```

**Response 200 :** `TrainingEnrollmentResponse` avec `status: COMPLETED`

---

#### DELETE `/api/v1/filiales/{filialeId}/training-enrollments/{id}/cancel`

Annuler une inscription.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `MANAGER`

**Response 200 :** `TrainingEnrollmentResponse` avec `status: CANCELLED`

---

#### GET `/api/v1/filiales/{filialeId}/training-enrollments/{id}`

Obtenir une inscription par ID.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `AUDITEUR`, `EMPLOYE`

**Response 200 :** `TrainingEnrollmentResponse`

---

#### GET `/api/v1/filiales/{filialeId}/training-enrollments/employees/{employeeId}`

Lister les inscriptions d'un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `AUDITEUR`, `EMPLOYE`

**Query params :** `status`, `page`, `size`

**Response 200 :** Liste paginée de `TrainingEnrollmentResponse`

---

#### GET `/api/v1/filiales/{filialeId}/training-enrollments/sessions/{sessionId}`

Lister les inscriptions d'une session.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `AUDITEUR`

**Query params :** `page`, `size`

**Response 200 :** Liste paginée de `TrainingEnrollmentResponse`

---

### 8.7 Plans de formation — `/api/v1/filiales/{filialeId}/training-plans`

#### POST `/api/v1/filiales/{filialeId}/training-plans`

Créer un plan de formation annuel.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "year": 2026,
  "budget": 5000000.00
}
```

**Validations :**
- `year` : entre 2000 et 2100
- `budget` : montant total alloué (BigDecimal)

**Response 201 :** `TrainingPlanResponse`

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "filialeId": "uuid",
    "year": 2026,
    "budget": 5000000.00,
    "status": "DRAFT",
    "approvedBy": null,
    "approvedAt": null,
    "items": [],
    "createdAt": "2026-01-01T00:00:00Z",
    "updatedAt": "2026-01-01T00:00:00Z"
  }
}
```

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 409 | `DUPLICATE_TRAINING_PLAN` | Un plan existe déjà pour cette filiale/année |

---

#### GET `/api/v1/filiales/{filialeId}/training-plans/{id}`

Obtenir un plan par ID.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

**Response 200 :** `TrainingPlanResponse`

---

#### GET `/api/v1/filiales/{filialeId}/training-plans`

Lister les plans de la filiale.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

**Query params :** `status` (optionnel — `DRAFT`, `APPROVED`, `CLOSED`), `page`, `size`

**Response 200 :** Liste paginée de `TrainingPlanResponse`

---

#### POST `/api/v1/filiales/{filialeId}/training-plans/{id}/items`

Ajouter une ligne au plan.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "catalogId": "uuid",
  "plannedSessions": 3,
  "allocatedBudget": 450000.00
}
```

**Response 201 :** `TrainingPlanItemResponse`

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "planId": "uuid",
    "catalogId": "uuid",
    "plannedSessions": 3,
    "allocatedBudget": 450000.00
  }
}
```

---

#### DELETE `/api/v1/filiales/{filialeId}/training-plans/{id}/items/{itemId}`

Supprimer une ligne du plan.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `{ "success": true, "message": "Ligne supprimée" }`

---

#### POST `/api/v1/filiales/{filialeId}/training-plans/{id}/approve`

Approuver un plan de formation.

**Accès :** `SUPER_ADMIN`, `DIRECTION`

**Response 200 :** `TrainingPlanResponse` avec `status: APPROVED`

---

#### POST `/api/v1/filiales/{filialeId}/training-plans/{id}/close`

Clôturer un plan de formation.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `TrainingPlanResponse` avec `status: CLOSED`

---

### 8.8 Certifications — `/api/v1/filiales/{filialeId}/certifications`

#### POST `/api/v1/filiales/{filialeId}/certifications`

Ajouter une certification à un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "employeeId": "uuid",
  "name": "AWS Solutions Architect Associate",
  "issuer": "Amazon Web Services",
  "obtainedDate": "2026-02-15",
  "expiryDate": "2029-02-15",
  "sessionId": "uuid"
}
```

**Validations :**
- `name`, `issuer`, `obtainedDate` : obligatoires
- `expiryDate` : nullable (certifications sans expiration)
- `sessionId` : nullable

**Response 201 :** `CertificationResponse`

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "employeeId": "uuid",
    "name": "AWS Solutions Architect Associate",
    "issuer": "Amazon Web Services",
    "obtainedDate": "2026-02-15",
    "expiryDate": "2029-02-15",
    "sessionId": "uuid",
    "createdAt": "2026-01-01T00:00:00Z",
    "updatedAt": "2026-01-01T00:00:00Z"
  }
}
```

---

#### PUT `/api/v1/filiales/{filialeId}/certifications/{id}`

Modifier une certification.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `CertificationResponse` mis à jour

---

#### GET `/api/v1/filiales/{filialeId}/certifications/{id}`

Obtenir une certification par ID.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `AUDITEUR`, `EMPLOYE`

**Response 200 :** `CertificationResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `CERTIFICATION_NOT_FOUND` | Certification introuvable |

---

#### GET `/api/v1/filiales/{filialeId}/certifications/employees/{employeeId}`

Lister les certifications d'un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `AUDITEUR`, `EMPLOYE`

**Query params :** `page`, `size`

**Response 200 :** Liste paginée de `CertificationResponse`

---

#### GET `/api/v1/filiales/{filialeId}/certifications/expiring`

Lister les certifications expirant avant une date donnée.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

**Query params :** `before` (obligatoire, format ISO : `2026-12-31`), `page`, `size`

**Response 200 :** Liste de `CertificationResponse`

> **Usage :** Idéal pour les alertes RH — certifications expirant dans les 30/60/90 prochains jours.

---

### 8.9 Types de sanction — `/api/v1/discipline/types`

> ⚠️ **Endpoint global** — Pas de `{filialeId}`. Le référentiel des types de sanction est commun à toutes les filiales.

#### POST `/api/v1/discipline/types`

Créer un type de sanction.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "name": "Avertissement écrit",
  "code": "WARNING",
  "description": "Sanction légère — premier avertissement formalisé",
  "legalDelayDays": 5
}
```

**Validations :**
- `name` : obligatoire, max 100 caractères
- `code` : enum `DisciplinarySanctionCode` — `WARNING`, `WRITTEN_WARNING`, `SUSPENSION`, `DEMOTION`, `DISMISSAL`
- `legalDelayDays` : délai légal de notification en jours

**Response 201 :** `DisciplinaryTypeResponse`

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "name": "Avertissement écrit",
    "code": "WARNING",
    "description": "...",
    "legalDelayDays": 5,
    "active": true
  }
}
```

---

#### PUT `/api/v1/discipline/types/{id}`

Modifier un type de sanction.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `DisciplinaryTypeResponse` mis à jour

---

#### GET `/api/v1/discipline/types/{id}`

Obtenir un type de sanction par ID.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `AUDITEUR`

**Response 200 :** `DisciplinaryTypeResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `DISCIPLINARY_TYPE_NOT_FOUND` | Type de sanction introuvable |

---

#### GET `/api/v1/discipline/types`

Lister tous les types de sanction.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `AUDITEUR`

**Response 200 :** Liste de `DisciplinaryTypeResponse`

---

#### GET `/api/v1/discipline/types/by-code/{code}`

Lister les types par code de sanction.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `AUDITEUR`

**Response 200 :** Liste de `DisciplinaryTypeResponse`

---

#### DELETE `/api/v1/discipline/types/{id}/deactivate`

Désactiver un type de sanction.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `{ "success": true, "message": "Type désactivé" }`

---

### 8.10 Dossiers disciplinaires — `/api/v1/filiales/{filialeId}/disciplinary-records`

#### POST `/api/v1/filiales/{filialeId}/disciplinary-records`

Créer un dossier disciplinaire.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "employeeId": "uuid",
  "typeId": "uuid",
  "description": "Absence injustifiée répétée (3 fois en 1 mois)",
  "incidentDate": "2026-05-10"
}
```

**Validations :**
- `employeeId`, `typeId`, `incidentDate` : obligatoires
- `description` : obligatoire

**Response 201 :** `DisciplinaryRecordResponse`

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "employeeId": "uuid",
    "filialeId": "uuid",
    "typeId": "uuid",
    "description": "Absence injustifiée répétée",
    "incidentDate": "2026-05-10",
    "notificationDate": null,
    "status": "DRAFT",
    "createdBy": "uuid",
    "rhValidatedBy": null,
    "rhValidatedAt": null,
    "directionValidatedBy": null,
    "directionValidatedAt": null,
    "attachments": [],
    "createdAt": "2026-05-31T00:00:00Z",
    "updatedAt": "2026-05-31T00:00:00Z"
  }
}
```

---

#### GET `/api/v1/filiales/{filialeId}/disciplinary-records/{id}`

Obtenir un dossier disciplinaire par ID.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

**Response 200 :** `DisciplinaryRecordResponse`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `DISCIPLINARY_RECORD_NOT_FOUND` | Dossier introuvable |

---

#### GET `/api/v1/filiales/{filialeId}/disciplinary-records`

Lister les dossiers disciplinaires de la filiale.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

**Query params :** `employeeId`, `sanctionCode` (`WARNING`, `WRITTEN_WARNING`, `SUSPENSION`, `DEMOTION`, `DISMISSAL`), `status` (`DRAFT`, `NOTIFIED`, `APPEALED`, `CLOSED`), `from`, `to` (dates ISO), `page`, `size`

**Response 200 :** Liste paginée de `DisciplinaryRecordResponse`

---

#### GET `/api/v1/filiales/{filialeId}/disciplinary-records/employees/{employeeId}`

Lister les dossiers disciplinaires d'un employé.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

**Query params :** `sanctionCode`, `status`, `from`, `to`, `page`, `size`

**Response 200 :** Liste paginée de `DisciplinaryRecordResponse`

---

#### POST `/api/v1/filiales/{filialeId}/disciplinary-records/{id}/notify`

Notifier l'employé d'une sanction.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{ "notificationDate": "2026-05-15" }
```

**Response 200 :** `DisciplinaryRecordResponse` avec `status: NOTIFIED`

**Erreurs possibles :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 422 | `INVALID_DISCIPLINARY_STATUS_TRANSITION` | Le dossier n'est pas en statut DRAFT |

---

#### POST `/api/v1/filiales/{filialeId}/disciplinary-records/{id}/appeal`

Enregistrer un recours contre une sanction.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`, `EMPLOYE`

**Response 200 :** `DisciplinaryRecordResponse` avec `status: APPEALED`

---

#### POST `/api/v1/filiales/{filialeId}/disciplinary-records/{id}/validate-rh`

Validation RH d'un dossier disciplinaire.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `DisciplinaryRecordResponse` avec `rhValidatedBy` et `rhValidatedAt` renseignés

---

#### POST `/api/v1/filiales/{filialeId}/disciplinary-records/{id}/validate-direction`

Validation Direction d'un dossier disciplinaire.

**Accès :** `SUPER_ADMIN`, `DIRECTION`

**Response 200 :** `DisciplinaryRecordResponse` avec `directionValidatedBy` et `directionValidatedAt` renseignés

---

#### POST `/api/v1/filiales/{filialeId}/disciplinary-records/{id}/close`

Clôturer un dossier disciplinaire.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `DisciplinaryRecordResponse` avec `status: CLOSED`

---

#### POST `/api/v1/filiales/{filialeId}/disciplinary-records/{id}/attachments`

Ajouter une pièce jointe à un dossier disciplinaire.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "fileName": "pv_entretien_2026_05_10.pdf",
  "filePath": "/uploads/discipline/pv_entretien_2026_05_10.pdf",
  "fileSize": 204800,
  "fileType": "application/pdf"
}
```

**Response 201 :** `DisciplinaryAttachmentResponse`

```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "recordId": "uuid",
    "fileName": "pv_entretien_2026_05_10.pdf",
    "filePath": "/uploads/discipline/pv_entretien_2026_05_10.pdf",
    "fileSize": 204800,
    "fileType": "application/pdf",
    "uploadedBy": "uuid",
    "uploadedAt": "2026-05-31T10:00:00Z"
  }
}
```

---

#### DELETE `/api/v1/filiales/{filialeId}/disciplinary-records/{id}/attachments/{attachmentId}`

Supprimer une pièce jointe d'un dossier disciplinaire.

**Accès :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :** `{ "success": true, "message": "Pièce jointe supprimée" }`

---

## 9. Endpoints Phase 6 — Recrutement & Stagiaires

> Base path filiale : `/api/v1/filiales/{filialeId}`

---

### 9.1 Offres de poste — `/api/v1/filiales/{filialeId}/job-postings`

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| POST | `/job-postings` | SUPER_ADMIN, ADMIN_RH | Créer une offre |
| PUT | `/job-postings/{id}` | SUPER_ADMIN, ADMIN_RH | Modifier une offre |
| GET | `/job-postings/{id}` | RH+, DIRECTION, MANAGER, AUDITEUR | Obtenir une offre |
| GET | `/job-postings` | RH+, DIRECTION, MANAGER, AUDITEUR | Lister les offres (paginé) |
| POST | `/job-postings/{id}/publish` | SUPER_ADMIN, ADMIN_RH | Publier une offre |
| POST | `/job-postings/{id}/close` | SUPER_ADMIN, ADMIN_RH | Clôturer une offre |
| POST | `/job-postings/{id}/cancel` | SUPER_ADMIN, ADMIN_RH | Annuler une offre |

**Filtres GET :** `?departmentId=`, `?contractType=`, `?status=`, `?search=`, `?page=0&size=20`

**Statuts valides :** `DRAFT`, `PUBLISHED`, `CLOSED`, `CANCELLED`

**Payload création :**
```json
{
  "departmentId": "uuid|null",
  "positionId": "uuid|null",
  "title": "Développeur Java Senior",
  "description": "Description du poste...",
  "requirements": "5 ans d'expérience Java...",
  "contractType": "CDI"
}
```

**Réponse :**
```json
{
  "success": true,
  "data": {
    "id": "uuid",
    "filialeId": "uuid",
    "departmentId": "uuid|null",
    "positionId": "uuid|null",
    "title": "Développeur Java Senior",
    "description": "...",
    "requirements": "...",
    "contractType": "CDI",
    "status": "DRAFT",
    "publishedAt": null,
    "closedAt": null,
    "createdBy": "uuid",
    "createdAt": "2026-05-31T10:00:00",
    "updatedAt": "2026-05-31T10:00:00"
  }
}
```

**Erreurs :** `JOB_POSTING_NOT_FOUND` (404)

---

### 9.2 Candidats — `/api/v1/filiales/{filialeId}/candidates`

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| POST | `/candidates` | SUPER_ADMIN, ADMIN_RH | Créer un candidat |
| PUT | `/candidates/{id}` | SUPER_ADMIN, ADMIN_RH | Modifier un candidat |
| GET | `/candidates/{id}` | RH+, DIRECTION, MANAGER, AUDITEUR | Obtenir un candidat |
| GET | `/candidates` | RH+, DIRECTION, MANAGER, AUDITEUR | Lister les candidats (paginé) |
| GET | `/candidates/talent-pool` | SUPER_ADMIN, ADMIN_RH, RESPONSABLE_FILIALE | Base de talents (paginé) |
| POST | `/candidates/{id}/advance-status` | SUPER_ADMIN, ADMIN_RH, MANAGER | Faire avancer le statut |
| POST | `/candidates/{id}/talent-pool` | SUPER_ADMIN, ADMIN_RH | Déplacer dans la base de talents |
| POST | `/candidates/{id}/convert-to-employee` | SUPER_ADMIN, ADMIN_RH | Convertir en employé |

**Filtres GET :** `?jobPostingId=`, `?status=`, `?source=`, `?search=`, `?page=0&size=20`

**Statuts candidat :** `SOURCED` → `APPLIED` → `PHONE_SCREEN` → `INTERVIEW` → `TECHNICAL_TEST` → `OFFER` → `HIRED` / `REJECTED` / `WITHDRAWN`

**Sources :** `LINKEDIN`, `INDEED`, `SPONTANEOUS`, `REFERRAL`, `JOBBOARD`, `INTERNAL`, `OTHER`

**Payload création :**
```json
{
  "jobPostingId": "uuid|null",
  "firstName": "Koné",
  "lastName": "Ismaël",
  "email": "ismael@example.com",
  "phone": "+225 07 00 00 00",
  "cvPath": "/uploads/cv/ismael.pdf",
  "source": "LINKEDIN"
}
```

**Payload advance-status :**
```json
{ "status": "INTERVIEW" }
```

**Payload convert-to-employee :**
```json
{ "employeeId": "uuid" }
```

**Erreurs :** `CANDIDATE_NOT_FOUND` (404), `CANDIDATE_ALREADY_HIRED` (409), `INVALID_CANDIDATE_STATUS_TRANSITION` (422)

---

### 9.3 Entretiens — `/api/v1/filiales/{filialeId}/interviews`

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| POST | `/interviews` | SUPER_ADMIN, ADMIN_RH, MANAGER | Planifier un entretien |
| GET | `/interviews/{id}` | RH+, DIRECTION, MANAGER, AUDITEUR | Obtenir un entretien |
| GET | `/interviews/candidates/{candidateId}` | RH+, DIRECTION, MANAGER, AUDITEUR | Entretiens d'un candidat |
| POST | `/interviews/{id}/complete` | SUPER_ADMIN, ADMIN_RH, MANAGER | Marquer terminé |
| POST | `/interviews/{id}/cancel` | SUPER_ADMIN, ADMIN_RH, MANAGER | Annuler |
| POST | `/interviews/{id}/no-show` | SUPER_ADMIN, ADMIN_RH, MANAGER | Absence du candidat |
| POST | `/interviews/{id}/feedbacks` | SUPER_ADMIN, ADMIN_RH, MANAGER, EMPLOYE | Soumettre un retour |
| GET | `/interviews/{id}/feedbacks` | SUPER_ADMIN, ADMIN_RH, RESPONSABLE_FILIALE, DIRECTION, AUDITEUR | Lister les retours |

**Types :** `PHONE`, `VIDEO`, `IN_PERSON`, `TECHNICAL`, `HR`

**Statuts :** `SCHEDULED`, `COMPLETED`, `CANCELLED`, `NO_SHOW`

**Payload planification :**
```json
{
  "candidateId": "uuid",
  "interviewerId": "uuid",
  "scheduledAt": "2026-06-15T14:00:00",
  "type": "IN_PERSON",
  "location": "Salle A, Menko Holding",
  "notes": "Prévoir portfolio"
}
```

**Payload retour :**
```json
{
  "rating": 4,
  "strengths": "Excellente communication, maîtrise technique",
  "weaknesses": "Peu d'expérience en équipe agile",
  "recommendation": "HIRE",
  "notes": "Candidat très prometteur"
}
```

**Recommandations :** `HIRE`, `REJECT`, `HOLD`

**Erreurs :** `INTERVIEW_NOT_FOUND` (404), `INTERVIEW_FEEDBACK_NOT_FOUND` (404), `DUPLICATE_INTERVIEW_FEEDBACK` (409)

---

### 9.4 Stagiaires — `/api/v1/filiales/{filialeId}/internships`

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| POST | `/internships` | SUPER_ADMIN, ADMIN_RH | Créer une convention |
| PUT | `/internships/{id}` | SUPER_ADMIN, ADMIN_RH | Modifier une convention |
| GET | `/internships/{id}` | RH+, DIRECTION, MANAGER, AUDITEUR | Obtenir une convention |
| GET | `/internships` | RH+, DIRECTION, MANAGER, AUDITEUR | Lister les stages (paginé) |
| POST | `/internships/{id}/activate` | SUPER_ADMIN, ADMIN_RH | Activer un stage |
| POST | `/internships/{id}/complete` | SUPER_ADMIN, ADMIN_RH | Clôturer un stage |
| POST | `/internships/{id}/cancel` | SUPER_ADMIN, ADMIN_RH | Annuler un stage |
| POST | `/internships/{id}/convert-to-employee` | SUPER_ADMIN, ADMIN_RH | Convertir en employé |
| POST | `/internships/{id}/evaluations` | SUPER_ADMIN, ADMIN_RH, MANAGER | Évaluer un stagiaire |
| GET | `/internships/{id}/evaluations` | RH+, DIRECTION, MANAGER, AUDITEUR | Lister les évaluations |

**Filtres GET :** `?departmentId=`, `?status=`, `?companyTutorId=`, `?page=0&size=20`

**Statuts :** `PENDING` → `ACTIVE` → `COMPLETED` / `CANCELLED`

**Payload création :**
```json
{
  "departmentId": "uuid|null",
  "studentFirstName": "Aïcha",
  "studentLastName": "Touré",
  "studentEmail": "aicha.toure@ecole.ci",
  "studentPhone": "+225 05 00 00 00",
  "school": "INPHB",
  "schoolTutor": "Pr. Konaté",
  "companyTutorId": "uuid",
  "subject": "Digitalisation des processus RH",
  "startDate": "2026-07-01",
  "endDate": "2026-09-30"
}
```

**Payload évaluation :**
```json
{
  "evaluationDate": "2026-09-25",
  "technicalRating": 4,
  "professionalRating": 5,
  "overallRating": 4,
  "strengths": "Très autonome, force de proposition",
  "improvements": "Gestion du temps à améliorer",
  "comments": "Stage très réussi",
  "recommendation": "HIRE"
}
```

**Recommandations :** `HIRE`, `GOOD_REFERENCE`, `STANDARD`, `NOT_RECOMMENDED`

**Erreurs :** `INTERNSHIP_NOT_FOUND` (404), `INTERNSHIP_EVALUATION_NOT_FOUND` (404), `INVALID_INTERNSHIP_STATUS_TRANSITION` (422)

---

## 10. Endpoints Phase 7 — Notifications, Planning & Santé-Sécurité

### Module 16 — Notifications in-app

> Endpoints user-centric : pas de `filialeId` dans l'URL. Le destinataire est le user connecté.

| Méthode | URL | Rôle requis | Description |
|---|---|---|---|
| `POST` | `/api/v1/notifications` | `SUPER_ADMIN`, `ADMIN_RH` | Créer une notification (usage interne) |
| `GET` | `/api/v1/notifications` | Tout utilisateur | Lister mes notifications |
| `GET` | `/api/v1/notifications/unread-count` | Tout utilisateur | Nombre de non lues |
| `PATCH` | `/api/v1/notifications/{id}/read` | Tout utilisateur | Marquer comme lue |
| `PATCH` | `/api/v1/notifications/read-all` | Tout utilisateur | Tout marquer comme lu |
| `DELETE` | `/api/v1/notifications/{id}` | Tout utilisateur | Supprimer une notification |

**Query params GET /notifications :** `unreadOnly` (boolean, défaut `false`), `page`, `size`

**Payload POST (admin) :**
```json
{
  "recipientId": "uuid",
  "filialeId": "uuid",
  "type": "LEAVE_APPROVED",
  "title": "Congé approuvé",
  "body": "Votre demande de congé du 01/06 au 05/06 a été approuvée.",
  "referenceType": "LEAVE_REQUEST",
  "referenceId": "uuid"
}
```

**Réponse notification :**
```json
{
  "id": "uuid",
  "recipientId": "uuid",
  "filialeId": "uuid",
  "type": "LEAVE_APPROVED",
  "title": "Congé approuvé",
  "body": "Votre demande de congé du 01/06 au 05/06 a été approuvée.",
  "read": false,
  "readAt": null,
  "referenceType": "LEAVE_REQUEST",
  "referenceId": "uuid",
  "createdAt": "2026-05-31T10:00:00Z"
}
```

**Erreurs :** `NOTIFICATION_NOT_FOUND` (404)

---

### Module 16 — Templates de notifications

| Méthode | URL | Rôle requis | Description |
|---|---|---|---|
| `POST` | `/api/v1/filiales/{filialeId}/notification-templates` | `SUPER_ADMIN`, `ADMIN_RH` | Créer un template |
| `GET` | `/api/v1/filiales/{filialeId}/notification-templates` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE` | Lister les templates |
| `GET` | `/api/v1/filiales/{filialeId}/notification-templates/{id}` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE` | Obtenir un template |
| `PUT` | `/api/v1/filiales/{filialeId}/notification-templates/{id}` | `SUPER_ADMIN`, `ADMIN_RH` | Mettre à jour |
| `POST` | `/api/v1/filiales/{filialeId}/notification-templates/{id}/toggle` | `SUPER_ADMIN`, `ADMIN_RH` | Activer/désactiver |
| `DELETE` | `/api/v1/filiales/{filialeId}/notification-templates/{id}` | `SUPER_ADMIN`, `ADMIN_RH` | Supprimer |

**Payload POST :**
```json
{
  "eventType": "LEAVE_APPROVED",
  "titleTemplate": "Congé approuvé",
  "bodyTemplate": "Votre congé du {{startDate}} au {{endDate}} a été approuvé."
}
```

**Règle métier :** Un seul template par `eventType` par filiale. Doublon → 409 `DUPLICATE_NOTIFICATION_TEMPLATE`.

**Erreurs :** `NOTIFICATION_TEMPLATE_NOT_FOUND` (404), `DUPLICATE_NOTIFICATION_TEMPLATE` (409)

---

### Module 16 — Webhooks

| Méthode | URL | Rôle requis | Description |
|---|---|---|---|
| `POST` | `/api/v1/filiales/{filialeId}/webhooks` | `SUPER_ADMIN`, `ADMIN_RH` | Créer un webhook |
| `GET` | `/api/v1/filiales/{filialeId}/webhooks` | `SUPER_ADMIN`, `ADMIN_RH` | Lister les webhooks |
| `GET` | `/api/v1/filiales/{filialeId}/webhooks/{id}` | `SUPER_ADMIN`, `ADMIN_RH` | Obtenir un webhook |
| `PUT` | `/api/v1/filiales/{filialeId}/webhooks/{id}` | `SUPER_ADMIN`, `ADMIN_RH` | Mettre à jour |
| `POST` | `/api/v1/filiales/{filialeId}/webhooks/{id}/toggle` | `SUPER_ADMIN`, `ADMIN_RH` | Activer/désactiver |
| `DELETE` | `/api/v1/filiales/{filialeId}/webhooks/{id}` | `SUPER_ADMIN`, `ADMIN_RH` | Supprimer |
| `GET` | `/api/v1/filiales/{filialeId}/webhooks/{id}/logs` | `SUPER_ADMIN`, `ADMIN_RH` | Historique livraisons |

**Payload POST :**
```json
{
  "url": "https://example.com/webhook",
  "secret": "hmac-secret-optionnel",
  "events": ["LEAVE_APPROVED", "EMPLOYEE_CREATED", "CONTRACT_EXPIRING"]
}
```

**Note sécurité :** Le champ `secret` n'est **jamais** retourné dans les réponses.

**Réponse log de livraison :**
```json
{
  "id": "uuid",
  "webhookConfigId": "uuid",
  "eventType": "LEAVE_APPROVED",
  "httpStatus": 200,
  "attemptCount": 1,
  "deliveredAt": "2026-05-31T10:05:00Z",
  "errorMessage": null,
  "createdAt": "2026-05-31T10:05:00Z"
}
```

**Erreurs :** `WEBHOOK_CONFIG_NOT_FOUND` (404)

---

### Module 17 — Visites médicales

| Méthode | URL | Rôle requis | Description |
|---|---|---|---|
| `POST` | `/api/v1/filiales/{filialeId}/medical-visits` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE` | Enregistrer une visite |
| `GET` | `/api/v1/filiales/{filialeId}/medical-visits` | RH+ | Lister (filtrée) |
| `GET` | `/api/v1/filiales/{filialeId}/medical-visits/{id}` | RH+ | Obtenir par ID |
| `GET` | `/api/v1/filiales/{filialeId}/medical-visits/employees/{employeeId}` | RH+ | Historique d'un employé |
| `GET` | `/api/v1/filiales/{filialeId}/medical-visits/expiring` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE` | Visites expirant bientôt |
| `PUT` | `/api/v1/filiales/{filialeId}/medical-visits/{id}` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE` | Mettre à jour |

**Query params GET liste :** `employeeId`, `visitType` (`EMBAUCHE`/`PERIODIQUE`/`REPRISE`/`SPONTANEE`), `result` (`APTE`/`APTE_RESTRICTIONS`/`INAPTE_TEMPORAIRE`/`INAPTE`), `page`, `size`

**Query params GET expiring :** `daysAhead` (défaut `30`)

**Payload POST :**
```json
{
  "employeeId": "uuid",
  "visitDate": "2026-05-31",
  "visitType": "PERIODIQUE",
  "result": "APTE",
  "doctorName": "Dr. Koné",
  "nextVisitDate": "2027-05-31",
  "restrictions": null,
  "notes": "RAS"
}
```

**Erreurs :** `MEDICAL_VISIT_NOT_FOUND` (404)

---

### Module 17 — Accidents de travail

| Méthode | URL | Rôle requis | Description |
|---|---|---|---|
| `POST` | `/api/v1/filiales/{filialeId}/work-accidents` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE` | Déclarer un accident |
| `GET` | `/api/v1/filiales/{filialeId}/work-accidents` | RH+ | Lister (filtrée) |
| `GET` | `/api/v1/filiales/{filialeId}/work-accidents/{id}` | RH+ | Obtenir par ID |
| `GET` | `/api/v1/filiales/{filialeId}/work-accidents/employees/{employeeId}` | RH+ | Accidents d'un employé |
| `PUT` | `/api/v1/filiales/{filialeId}/work-accidents/{id}` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE` | Mettre à jour |
| `POST` | `/api/v1/filiales/{filialeId}/work-accidents/{id}/status` | `SUPER_ADMIN`, `ADMIN_RH` | Changer le statut |
| `POST` | `/api/v1/filiales/{filialeId}/work-accidents/{id}/cnps` | `SUPER_ADMIN`, `ADMIN_RH` | Déclarer à la CNPS |

**Statuts accident :** `DECLARED` → `UNDER_INVESTIGATION` → `CLOSED`

**Sévérités :** `BENIN`, `MOYEN`, `GRAVE`, `MORTEL`

**Payload POST /status :**
```json
{ "status": "UNDER_INVESTIGATION" }
```

**Erreurs :** `WORK_ACCIDENT_NOT_FOUND` (404)

---

### Module 17 — Fiches de sécurité

| Méthode | URL | Rôle requis | Description |
|---|---|---|---|
| `POST` | `/api/v1/filiales/{filialeId}/safety-sheets` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE` | Créer une fiche |
| `GET` | `/api/v1/filiales/{filialeId}/safety-sheets` | Tous | Lister |
| `GET` | `/api/v1/filiales/{filialeId}/safety-sheets/{id}` | Tous | Obtenir par ID |
| `PUT` | `/api/v1/filiales/{filialeId}/safety-sheets/{id}` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE` | Mettre à jour (incrémente version) |
| `POST` | `/api/v1/filiales/{filialeId}/safety-sheets/{id}/archive` | `SUPER_ADMIN`, `ADMIN_RH` | Archiver |

**Query params GET :** `positionId` (optionnel, filtrer par poste)

**Règle métier :** Chaque `PUT` incrémente le champ `version`. La réponse inclut le numéro de version (`v1`, `v2`…).

**Erreurs :** `SAFETY_SHEET_NOT_FOUND` (404)

---

### Module 18 — Types de shifts

| Méthode | URL | Rôle requis | Description |
|---|---|---|---|
| `POST` | `/api/v1/filiales/{filialeId}/shift-types` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE` | Créer un type |
| `GET` | `/api/v1/filiales/{filialeId}/shift-types` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER` | Lister |
| `GET` | `/api/v1/filiales/{filialeId}/shift-types/{id}` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER` | Obtenir par ID |
| `PUT` | `/api/v1/filiales/{filialeId}/shift-types/{id}` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE` | Mettre à jour |
| `POST` | `/api/v1/filiales/{filialeId}/shift-types/{id}/toggle` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE` | Activer/désactiver |

**Query params GET :** `activeOnly` (boolean, défaut `true`)

**Payload POST :**
```json
{
  "name": "Matin",
  "startTime": "06:00:00",
  "endTime": "14:00:00",
  "breakDurationMinutes": 30,
  "color": "#4CAF50"
}
```

**Erreurs :** `SHIFT_TYPE_NOT_FOUND` (404)

---

### Module 18 — Plannings hebdomadaires

| Méthode | URL | Rôle requis | Description |
|---|---|---|---|
| `POST` | `/api/v1/filiales/{filialeId}/schedules` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `MANAGER` | Créer un planning |
| `GET` | `/api/v1/filiales/{filialeId}/schedules` | RH+MANAGER | Lister |
| `GET` | `/api/v1/filiales/{filialeId}/schedules/{id}` | RH+MANAGER | Obtenir par ID |
| `POST` | `/api/v1/filiales/{filialeId}/schedules/{id}/publish` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE` | Publier (DRAFT→PUBLISHED) |
| `POST` | `/api/v1/filiales/{filialeId}/schedules/{id}/archive` | `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE` | Archiver (PUBLISHED→ARCHIVED) |
| `POST` | `/api/v1/filiales/{filialeId}/schedules/{id}/assignments` | RH+MANAGER | Affecter un employé à un shift |
| `GET` | `/api/v1/filiales/{filialeId}/schedules/{id}/assignments` | RH+MANAGER | Lister les affectations |
| `DELETE` | `/api/v1/filiales/{filialeId}/schedules/{id}/assignments/{assignmentId}` | RH+MANAGER | Supprimer une affectation |
| `GET` | `/api/v1/filiales/{filialeId}/schedules/{id}/conflicts` | RH+MANAGER | Détecter les conflits |

**Statuts planning :** `DRAFT` → `PUBLISHED` → `ARCHIVED`

**Règles métier :**
- `publish` : uniquement depuis `DRAFT` → sinon 422 `INVALID_SCHEDULE_STATUS_TRANSITION`
- `archive` : uniquement depuis `PUBLISHED` → sinon 422 `INVALID_SCHEDULE_STATUS_TRANSITION`
- `assignShift` : impossible sur un planning `ARCHIVED` → 422
- Doublon d'affectation (même employé, même jour) → 409 `DUPLICATE_SHIFT_ASSIGNMENT`

**Payload POST /assignments :**
```json
{
  "employeeId": "uuid",
  "shiftTypeId": "uuid",
  "dayDate": "2026-06-02",
  "notes": "Remplacement Dupont"
}
```

**Réponse GET /conflicts :**
```json
[
  {
    "employeeId": "uuid",
    "dayDate": "2026-06-02",
    "message": "Conflit détecté pour l'employé uuid le 2026-06-02"
  }
]
```

**Erreurs :** `WEEKLY_SCHEDULE_NOT_FOUND` (404), `INVALID_SCHEDULE_STATUS_TRANSITION` (422), `DUPLICATE_SHIFT_ASSIGNMENT` (409)

---

## 11. Endpoints Phase 8 — Dashboard RH & Rapports / Exports

### Vue d'ensemble

| Catégorie | Nb endpoints | Rôles minimum |
|---|---|---|
| Dashboard | 9 | `DIRECTION` |
| Rapports & Exports | 6 | `AUDITEUR` / `ADMIN_RH` |

> Tous les endpoints de cette phase sont accessibles via `GET /api/v1/filiales/{filialeId}/dashboard/**` et `GET /api/v1/filiales/{filialeId}/reports/**`.
> L'isolation par filiale est appliquée : un `ADMIN_RH` de la filiale A ne voit pas les données de la filiale B.

---

### 11.1 Dashboard RH

#### `GET /api/v1/filiales/{filialeId}/dashboard/overview`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

Vue d'ensemble des KPIs principaux de la filiale. Les taux de turnover et d'absentéisme correspondent au mois courant.

**Réponse :**
```json
{
  "success": true,
  "data": {
    "totalEmployees": 120,
    "activeEmployees": 108,
    "inactiveEmployees": 5,
    "onLeaveEmployees": 7,
    "openJobPostings": 3,
    "pendingLeaveRequests": 12,
    "expiringContractsNext30Days": 4,
    "expiringContractsNext7Days": 1,
    "expiredMedicalVisits": 6,
    "pendingEvaluations": 9,
    "monthlyTurnoverRate": 2.5,
    "absenteeismRate": 3.1
  }
}
```

**Erreurs :** aucune spécifique (filiale validée par JWT)

---

#### `GET /api/v1/filiales/{filialeId}/dashboard/headcount-by-department`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `AUDITEUR`

**Réponse :**
```json
{
  "success": true,
  "data": [
    {
      "departmentId": "uuid-dept",
      "departmentName": "Ressources Humaines",
      "count": 15,
      "activeCount": 14
    }
  ]
}
```

---

#### `GET /api/v1/filiales/{filialeId}/dashboard/turnover?year={year}&month={month}`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

**Paramètres :**

| Paramètre | Type | Requis | Description |
|---|---|---|---|
| `year` | `int` | ✅ | Année (ex: 2026) |
| `month` | `int` | ❌ | Mois 1-12. Absent = 12 mois (toute l'année) |

**Règle :** Taux = (départs du mois / effectif moyen non terminé) × 100.

**Réponse (annuelle — 12 entrées) :**
```json
{
  "success": true,
  "data": [
    { "year": 2026, "month": 1, "departures": 2, "arrivals": 3, "averageHeadcount": 118, "turnoverRate": 1.69 },
    { "year": 2026, "month": 2, "departures": 0, "arrivals": 1, "averageHeadcount": 118, "turnoverRate": 0.0 }
  ]
}
```

---

#### `GET /api/v1/filiales/{filialeId}/dashboard/absenteeism?year={year}&month={month}`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

**Paramètres :** identiques à `/turnover`.

**Règle :** Taux = (jours absents / (effectif × 22 jours ouvrés)) × 100.

**Réponse :**
```json
{
  "success": true,
  "data": [
    { "year": 2026, "month": 6, "totalTheoreticalDays": 2640, "absentDays": 82, "absenteeismRate": 3.1 }
  ]
}
```

---

#### `GET /api/v1/filiales/{filialeId}/dashboard/age-pyramid`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

Tranches d'âge : `< 25 ans`, `25-34 ans`, `35-44 ans`, `45-54 ans`, `55+ ans`. Employés actifs uniquement (hors RESIGNED/TERMINATED).

**Réponse :**
```json
{
  "success": true,
  "data": [
    { "ageRange": "25-34 ans", "maleCount": 22, "femaleCount": 18, "total": 40 },
    { "ageRange": "35-44 ans", "maleCount": 31, "femaleCount": 27, "total": 58 }
  ]
}
```

---

#### `GET /api/v1/filiales/{filialeId}/dashboard/contract-distribution`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

**Réponse :**
```json
{
  "success": true,
  "data": [
    { "contractType": "CDI", "count": 85, "percentage": 70.83 },
    { "contractType": "CDD", "count": 25, "percentage": 20.83 },
    { "contractType": "STAGE", "count": 10, "percentage": 8.33 }
  ]
}
```

---

#### `GET /api/v1/filiales/{filialeId}/dashboard/gender-distribution`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

**Réponse :**
```json
{
  "success": true,
  "data": [
    { "gender": "MALE", "count": 72, "percentage": 60.0 },
    { "gender": "FEMALE", "count": 48, "percentage": 40.0 }
  ]
}
```

---

#### `GET /api/v1/filiales/{filialeId}/dashboard/seniority-distribution`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

Tranches : `0-1 an`, `1-3 ans`, `3-5 ans`, `5-10 ans`, `10+ ans`.

**Réponse :**
```json
{
  "success": true,
  "data": [
    { "seniorityRange": "0-1 an",  "count": 18, "percentage": 15.0 },
    { "seniorityRange": "1-3 ans", "count": 32, "percentage": 26.67 },
    { "seniorityRange": "10+ ans", "count": 25, "percentage": 20.83 }
  ]
}
```

---

#### `GET /api/v1/filiales/{filialeId}/dashboard/alerts`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`

Alertes RH actives générées automatiquement.

**Sévérités :** `CRITICAL` > `HIGH` > `MEDIUM` > `LOW`

**Types d'alertes :**

| `alertType` | Sévérité | Déclencheur |
|---|---|---|
| `EXPIRING_CONTRACT_URGENT` | `CRITICAL` | Contrats expirant dans ≤ 7 jours |
| `EXPIRING_CONTRACT` | `HIGH` ou `MEDIUM` | Contrats expirant dans 8-30 jours (HIGH si > 5) |
| `EXPIRED_MEDICAL_VISIT` | `HIGH` | Visites médicales expirées |
| `PENDING_LEAVE_REQUESTS` | `MEDIUM` | > 10 demandes de congé en attente |
| `PENDING_EVALUATIONS` | `LOW` | Évaluations non clôturées |

**Réponse :**
```json
{
  "success": true,
  "data": [
    {
      "alertType": "EXPIRING_CONTRACT_URGENT",
      "severity": "CRITICAL",
      "message": "1 contrat(s) expirant dans les 7 prochains jours",
      "entityId": null,
      "entityType": "CONTRACT",
      "dueDate": "2026-06-08"
    },
    {
      "alertType": "EXPIRED_MEDICAL_VISIT",
      "severity": "HIGH",
      "message": "6 visite(s) médicale(s) expirée(s)",
      "entityId": null,
      "entityType": "MEDICAL_VISIT",
      "dueDate": "2026-06-01"
    }
  ]
}
```

---

### 11.2 Rapports & Exports

> **Important :** Ces endpoints retournent un fichier binaire (`byte[]`), **pas** un `ApiResponse<T>` JSON.
>
> Le header `Content-Disposition: attachment; filename="..."` est toujours présent.
> Le frontend doit déclencher le téléchargement côté client (`window.open()`, `<a download>`, Blob, etc.).

**Formats disponibles :** `PDF` | `EXCEL` | `CSV`

**Paramètre commun :** `?format=PDF` (défaut selon l'endpoint, voir tableau)

| Endpoint | Format défaut |
|---|---|
| `/reports/personnel-register` | `PDF` |
| `/reports/monthly-hr` | `PDF` |
| `/reports/leaves` | `EXCEL` |
| `/reports/attendance` | `EXCEL` |
| `/reports/disciplinary` | `PDF` |
| `/reports/payroll` | `EXCEL` |

---

#### `GET /api/v1/filiales/{filialeId}/reports/personnel-register?format={format}`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

Registre réglementaire complet du personnel.

**Headers réponse :**
```
Content-Type: application/pdf  (ou application/vnd.openxmlformats-officedocument.spreadsheetml.sheet / text/csv)
Content-Disposition: attachment; filename="registre_personnel_20260601.pdf"
Content-Length: <bytes>
```

**Colonnes :** `matricule`, `nom`, `prenom`, `genre`, `date_naissance`, `filiale`, `departement`, `poste`, `type_contrat`, `date_embauche`, `statut`, `cnps`

**Erreurs :** `REPORT_GENERATION_ERROR` (500)

---

#### `GET /api/v1/filiales/{filialeId}/reports/monthly-hr?year={year}&month={month}&format={format}`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `AUDITEUR`

Rapport RH mensuel par employé : solde congés, présences, absences.

**Paramètres :**

| Paramètre | Type | Requis |
|---|---|---|
| `year` | `int` | ✅ |
| `month` | `int` (1-12) | ✅ |
| `format` | `PDF`\|`EXCEL`\|`CSV` | ❌ (défaut: `PDF`) |

**Colonnes :** `matricule`, `nom`, `prenom`, `departement`, `poste`, `type_contrat`, `statut`, `solde_conges`, `jours_presences`, `jours_absences`

**Erreurs :** `REPORT_GENERATION_ERROR` (500)

---

#### `GET /api/v1/filiales/{filialeId}/reports/leaves?from={date}&to={date}&format={format}`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `AUDITEUR`

**Paramètres :**

| Paramètre | Type | Requis | Format |
|---|---|---|---|
| `from` | `string` | ✅ | ISO date `YYYY-MM-DD` |
| `to` | `string` | ✅ | ISO date `YYYY-MM-DD` |
| `format` | `PDF`\|`EXCEL`\|`CSV` | ❌ (défaut: `EXCEL`) | |

**Colonnes :** `employe`, `matricule`, `type_conge`, `date_debut`, `date_fin`, `duree_jours`, `statut`, `commentaire`

---

#### `GET /api/v1/filiales/{filialeId}/reports/attendance?from={date}&to={date}&format={format}`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `RESPONSABLE_FILIALE`, `DIRECTION`, `MANAGER`, `AUDITEUR`

**Paramètres :** identiques à `/reports/leaves`.

**Colonnes :** `employe`, `matricule`, `date`, `heure_arrivee`, `heure_depart`, `retard_minutes`, `heures_supplementaires`

---

#### `GET /api/v1/filiales/{filialeId}/reports/disciplinary?year={year}&format={format}`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `DIRECTION`, `AUDITEUR`

**Paramètres :**

| Paramètre | Type | Requis |
|---|---|---|
| `year` | `int` | ✅ |
| `format` | `PDF`\|`EXCEL`\|`CSV` | ❌ (défaut: `PDF`) |

**Colonnes :** `employe`, `matricule`, `type_sanction`, `date_sanction`, `statut`, `description`

---

#### `GET /api/v1/filiales/{filialeId}/reports/payroll?year={year}&month={month}&format={format}`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `DIRECTION`

> **Note :** Module paie (phase 19) non encore implémenté. Les colonnes financières (`salaire_base`, `primes`, `retenues`, `net_a_payer`) retournent `0`. La structure est prête pour l'intégration future.

**Colonnes :** `matricule`, `nom`, `prenom`, `departement`, `poste`, `salaire_base`, `primes`, `retenues`, `net_a_payer`

---

### 11.3 Matrice accès Phase 8

| Endpoint | `EMPLOYE` | `MANAGER` | `AUDITEUR` | `DIRECTION` | `RESPONSABLE_FILIALE` | `ADMIN_RH` | `SUPER_ADMIN` |
|---|---|---|---|---|---|---|---|
| dashboard/overview | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| dashboard/headcount-by-department | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| dashboard/turnover | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| dashboard/absenteeism | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| dashboard/age-pyramid | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| dashboard/contract-distribution | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| dashboard/gender-distribution | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| dashboard/seniority-distribution | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| dashboard/alerts | ❌ | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ |
| reports/personnel-register | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| reports/monthly-hr | ❌ | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ |
| reports/leaves | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| reports/attendance | ❌ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| reports/disciplinary | ❌ | ❌ | ✅ | ✅ | ❌ | ✅ | ✅ |
| reports/payroll | ❌ | ❌ | ❌ | ✅ | ❌ | ✅ | ✅ |

---

## 12. Endpoints Phase 9

> Phase 9 : Export logs d'audit (Module 15), Préparation Paie (Module 19), Import/Export CSV Employés & Catalogue Webhooks (Module 20).

---

### 12.1 Audit — Export CSV

#### `GET /api/v1/admin/audit/export`

**Rôles :** `SUPER_ADMIN`, `AUDITEUR`

Télécharger les logs d'audit filtrés au format CSV. Mêmes paramètres de filtre que `GET /api/v1/admin/audit/logs`.

**Paramètres de requête (tous optionnels) :**

| Paramètre | Type | Description |
|---|---|---|
| `actorId` | `UUID` | Filtrer par utilisateur ayant effectué l'action |
| `action` | `string` | Filtrer par type d'action (ex. `CREATE`, `DELETE`) |
| `entityType` | `string` | Filtrer par type d'entité (ex. `EMPLOYEE`, `LEAVE`) |
| `filialeId` | `UUID` | Filtrer par filiale |
| `from` | `ISO datetime` | Début de période |
| `to` | `ISO datetime` | Fin de période |

**Headers réponse :**
```
Content-Type: text/csv;charset=UTF-8
Content-Disposition: attachment; filename="audit-logs.csv"
```

**Colonnes CSV :** `id`, `actorId`, `actorEmail`, `action`, `entityType`, `entityId`, `filialeId`, `success`, `ipAddress`, `createdAt`

**Exemple de ligne :**
```
550e8400-e29b-41d4-a716-446655440000,d44a1f3c-...,rh@menko.com,CREATE,EMPLOYEE,...,true,192.168.1.10,2026-06-01T08:00:00
```

**Erreurs :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 403 | `PERMISSION_DENIED` | Rôle insuffisant |

---

### 12.2 Préparation Paie — `/api/v1/filiales/{filialeId}/payroll-elements`

> **Module 19 — Éléments variables de paie.**
> Gère les primes, retenues, avances, indemnités et autres éléments par employé et par période (année/mois).

#### Types d'éléments (`elementType`)

| Valeur | Description |
|---|---|
| `BONUS` | Prime ou gratification |
| `DEDUCTION` | Retenue sur salaire |
| `ADVANCE` | Avance sur salaire |
| `ALLOWANCE` | Indemnité (transport, logement…) |
| `OTHER` | Autre élément variable |

---

#### `POST /api/v1/filiales/{filialeId}/payroll-elements`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`

**Request body :**
```json
{
  "employeeId": "d44a1f3c-1111-2222-3333-aabbccddeeff",
  "elementType": "BONUS",
  "year": 2026,
  "month": 6,
  "label": "Prime de performance Q2",
  "amount": 150000.00,
  "description": "Objectifs trimestriels atteints à 110%"
}
```

**Validations :**
| Champ | Règle |
|---|---|
| `employeeId` | Obligatoire, UUID valide |
| `elementType` | Obligatoire, valeur de l'enum ci-dessus |
| `year` | Obligatoire, entre 2000 et 2100 |
| `month` | Obligatoire, entre 1 et 12 |
| `label` | Obligatoire, non vide |
| `amount` | Obligatoire, > 0.01 |
| `description` | Optionnel |

**Response 201 :**
```json
{
  "success": true,
  "message": "Élément de paie créé",
  "data": {
    "id": "aa11bb22-...",
    "employeeId": "d44a1f3c-...",
    "filialeId": "f1a1e1d1-...",
    "year": 2026,
    "month": 6,
    "elementType": "BONUS",
    "label": "Prime de performance Q2",
    "amount": 150000.00,
    "description": "Objectifs trimestriels atteints à 110%",
    "createdBy": "...",
    "createdAt": "2026-06-01T09:00:00",
    "updatedAt": "2026-06-01T09:00:00"
  }
}
```

**Erreurs :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Champ manquant ou invalide |
| 403 | `PERMISSION_DENIED` | Accès refusé ou cross-filiale |

---

#### `PUT /api/v1/filiales/{filialeId}/payroll-elements/{id}`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`

Tous les champs sont optionnels — seuls les champs fournis sont modifiés.

**Request body :**
```json
{
  "elementType": "ALLOWANCE",
  "label": "Indemnité de transport",
  "amount": 25000.00,
  "description": "Révision mensuelle"
}
```

**Response 200 :** objet `PayrollElementResponse` mis à jour.

**Erreurs :**
| Code HTTP | Code erreur | Cause |
|---|---|---|
| 404 | `PAYROLL_ELEMENT_NOT_FOUND` | Élément introuvable ou hors filiale |

---

#### `DELETE /api/v1/filiales/{filialeId}/payroll-elements/{id}`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`

**Response 200 :**
```json
{ "success": true, "message": "Élément de paie supprimé" }
```

---

#### `GET /api/v1/filiales/{filialeId}/payroll-elements/{id}`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `DIRECTION`

**Response 200 :** objet `PayrollElementResponse`.

---

#### `GET /api/v1/filiales/{filialeId}/payroll-elements?year={year}&month={month}`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `DIRECTION`

Liste paginée des éléments de paie pour la filiale et la période.

**Paramètres de requête :**

| Paramètre | Type | Requis | Défaut |
|---|---|---|---|
| `year` | `int` | ✅ | — |
| `month` | `int` (1-12) | ✅ | — |
| `page` | `int` | ❌ | `0` |
| `size` | `int` | ❌ | `20` |

**Response 200 :**
```json
{
  "success": true,
  "data": {
    "content": [ { "id": "...", "employeeId": "...", "elementType": "BONUS", "amount": 150000.00, "..." } ],
    "page": 0,
    "size": 20,
    "totalElements": 42,
    "totalPages": 3,
    "first": true,
    "last": false
  }
}
```

---

#### `GET /api/v1/filiales/{filialeId}/payroll-elements/employee/{employeeId}?year={year}&month={month}`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `DIRECTION`, `MANAGER`

Tous les éléments de paie d'un employé pour une période. Retourne un tableau (non paginé).

**Response 200 :**
```json
{
  "success": true,
  "data": [
    { "id": "...", "elementType": "BONUS", "label": "Prime Q2", "amount": 150000.00 },
    { "id": "...", "elementType": "ALLOWANCE", "label": "Transport", "amount": 25000.00 }
  ]
}
```

---

#### `GET /api/v1/filiales/{filialeId}/payroll-elements/summary?year={year}&month={month}`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`, `DIRECTION`

Résumé agrégé par type d'élément pour la filiale et la période.

**Response 200 :**
```json
{
  "success": true,
  "data": {
    "filialeId": "f1a1e1d1-...",
    "year": 2026,
    "month": 6,
    "totalBonuses": 450000.00,
    "totalDeductions": 75000.00,
    "totalAdvances": 50000.00,
    "totalAllowances": 200000.00,
    "totalOther": 0.00,
    "elementCount": 18,
    "employeeCount": 12
  }
}
```

---

### 12.3 Import/Export CSV Employés

#### `GET /api/v1/filiales/{filialeId}/employees/export`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`

Exporte tous les employés actifs de la filiale en fichier CSV (UTF-8).

**Headers réponse :**
```
Content-Type: text/csv;charset=UTF-8
Content-Disposition: attachment; filename="employees-{filialeId}.csv"
```

**Colonnes CSV (19 colonnes) :**
```
matricule,prenom,nom,genre,dateNaissance,nationalite,numeroCni,numeroCnps,
emailProfessionnel,emailPersonnel,telephone,adresse,ville,pays,
dateEmbauche,typeContrat,debutContrat,finContrat,statut
```

**Valeurs d'énumération :**
- `genre` : `MALE` | `FEMALE` | `OTHER`
- `typeContrat` : `CDI` | `CDD` | `STAGE` | `CONSULTANT` | `FREELANCE`
- `statut` : `ACTIVE` | `PROBATION` | `SUSPENDED` | `ON_LEAVE` | `RESIGNED` | `TERMINATED`

**Exemple de ligne :**
```
MK-001,Jean,Dupont,MALE,1990-03-15,Ivoirienne,CI12345,CNPS98765,j.dupont@menko.com,,+22501234567,Cocody,Abidjan,Côte d'Ivoire,2022-01-10,CDI,2022-01-10,,ACTIVE
```

---

#### `POST /api/v1/filiales/{filialeId}/employees/import`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`

**Content-Type :** `multipart/form-data`

**Paramètre form :**
| Champ | Type | Description |
|---|---|---|
| `file` | `file` | Fichier CSV au format ci-dessus |

**Logique :**
- Si `matricule` existe dans la filiale → **mise à jour** des champs fournis
- Si `matricule` absent → **création** d'un nouvel employé (`statut=ACTIVE` par défaut)
- Ligne invalide (< 3 colonnes, matricule/prenom/nom vides) → ignorée + message d'erreur

**Response 200 :**
```json
{
  "success": true,
  "message": "Import terminé : 5 créés, 12 mis à jour, 2 ignorés",
  "data": {
    "created": 5,
    "updated": 12,
    "skipped": 2,
    "errors": [
      "Ligne 7 : matricule/prenom/nom obligatoires",
      "Ligne 15 : moins de 3 colonnes, ignorée"
    ]
  }
}
```

> **Note :** L'import retourne toujours 200 même si des lignes sont ignorées. Vérifier le champ `skipped` et `errors` pour les anomalies.

---

### 12.4 Catalogue des événements Webhook

#### `GET /api/v1/webhooks/events`

**Rôles :** `SUPER_ADMIN`, `ADMIN_RH`

Retourne la liste statique de tous les types d'événements disponibles pour les abonnements webhook.

**Response 200 :**
```json
{
  "success": true,
  "data": [
    { "eventType": "employee.created",         "category": "Personnel",     "description": "Un employé a été créé" },
    { "eventType": "employee.updated",         "category": "Personnel",     "description": "Les informations d'un employé ont été modifiées" },
    { "eventType": "employee.status.changed",  "category": "Personnel",     "description": "Le statut d'un employé a changé" },
    { "eventType": "employee.terminated",      "category": "Personnel",     "description": "Le contrat d'un employé a pris fin" },
    { "eventType": "leave.requested",          "category": "Congés",        "description": "Une demande de congé a été soumise" },
    { "eventType": "leave.approved",           "category": "Congés",        "description": "Une demande de congé a été approuvée" },
    { "eventType": "leave.rejected",           "category": "Congés",        "description": "Une demande de congé a été refusée" },
    { "eventType": "leave.cancelled",          "category": "Congés",        "description": "Une demande de congé a été annulée" },
    { "eventType": "document.uploaded",        "category": "Documents",     "description": "Un document RH a été téléversé" },
    { "eventType": "evaluation.created",       "category": "Évaluations",   "description": "Une évaluation a été créée" },
    { "eventType": "evaluation.submitted",     "category": "Évaluations",   "description": "Une évaluation a été soumise" },
    { "eventType": "evaluation.completed",     "category": "Évaluations",   "description": "Une évaluation a été finalisée" },
    { "eventType": "payroll.element.created",  "category": "Paie",          "description": "Un élément variable de paie a été ajouté" },
    { "eventType": "payroll.element.updated",  "category": "Paie",          "description": "Un élément variable de paie a été modifié" },
    { "eventType": "payroll.element.deleted",  "category": "Paie",          "description": "Un élément variable de paie a été supprimé" },
    { "eventType": "job.posting.created",      "category": "Recrutement",   "description": "Une offre d'emploi a été publiée" },
    { "eventType": "job.posting.closed",       "category": "Recrutement",   "description": "Une offre d'emploi a été clôturée" },
    { "eventType": "candidate.hired",          "category": "Recrutement",   "description": "Un candidat a été embauché" },
    { "eventType": "internship.started",       "category": "Stages",        "description": "Un stage a démarré" },
    { "eventType": "internship.completed",     "category": "Stages",        "description": "Un stage s'est terminé" },
    { "eventType": "internship.converted",     "category": "Stages",        "description": "Un stagiaire a été converti en employé" },
    { "eventType": "disciplinary.record.created", "category": "Discipline", "description": "Un dossier disciplinaire a été ouvert" },
    { "eventType": "medical.visit.scheduled",  "category": "Santé & Sécu",  "description": "Une visite médicale a été planifiée" },
    { "eventType": "notification.sent",        "category": "Notifications", "description": "Une notification a été émise" },
    { "eventType": "webhook.delivery.failed",  "category": "Webhooks",      "description": "La livraison d'un webhook a échoué" }
  ]
}
```

> **Usage :** Utiliser les valeurs `eventType` dans le champ `events` lors de la création d'un webhook (`POST /api/v1/filiales/{filialeId}/webhooks`).

---

### 12.5 Matrice accès Phase 9

| Endpoint | `EMPLOYE` | `MANAGER` | `AUDITEUR` | `DIRECTION` | `ADMIN_RH` | `SUPER_ADMIN` |
|---|---|---|---|---|---|---|
| `GET /admin/audit/export` | ❌ | ❌ | ✅ | ❌ | ❌ | ✅ |
| `POST payroll-elements` | ❌ | ❌ | ❌ | ❌ | ✅ | ✅ |
| `PUT payroll-elements/{id}` | ❌ | ❌ | ❌ | ❌ | ✅ | ✅ |
| `DELETE payroll-elements/{id}` | ❌ | ❌ | ❌ | ❌ | ✅ | ✅ |
| `GET payroll-elements/{id}` | ❌ | ❌ | ❌ | ✅ | ✅ | ✅ |
| `GET payroll-elements (liste)` | ❌ | ❌ | ❌ | ✅ | ✅ | ✅ |
| `GET payroll-elements/employee/{id}` | ❌ | ✅ | ❌ | ✅ | ✅ | ✅ |
| `GET payroll-elements/summary` | ❌ | ❌ | ❌ | ✅ | ✅ | ✅ |
| `GET employees/export` | ❌ | ❌ | ❌ | ❌ | ✅ | ✅ |
| `POST employees/import` | ❌ | ❌ | ❌ | ❌ | ✅ | ✅ |
| `GET /webhooks/events` | ❌ | ❌ | ❌ | ❌ | ✅ | ✅ |

---

## 13. Codes d'erreur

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
| `LEAVE_TYPE_NOT_FOUND` | 404 | Type de congé introuvable |
| `HOLIDAY_NOT_FOUND` | 404 | Jour férié introuvable |
| `LEAVE_REQUEST_NOT_FOUND` | 404 | Demande de congé introuvable |
| `LEAVE_BALANCE_NOT_FOUND` | 404 | Solde de congé introuvable |
| `TIMESHEET_NOT_FOUND` | 404 | Feuille de temps introuvable |
| `OVERTIME_REQUEST_NOT_FOUND` | 404 | Demande d'heures supplémentaires introuvable |
| `INSUFFICIENT_LEAVE_BALANCE` | 422 | Solde de congé insuffisant pour la période demandée |
| `LEAVE_REQUEST_OVERLAP` | 422 | Chevauchement avec une demande de congé existante sur la même période |
| `EVALUATION_TEMPLATE_NOT_FOUND` | 404 | Modèle d'évaluation introuvable |
| `EVALUATION_NOT_FOUND` | 404 | Évaluation introuvable |
| `OBJECTIVE_NOT_FOUND` | 404 | Objectif introuvable |
| `TRAINING_CATALOG_NOT_FOUND` | 404 | Formation du catalogue introuvable |
| `TRAINING_SESSION_NOT_FOUND` | 404 | Session de formation introuvable |
| `TRAINING_ENROLLMENT_NOT_FOUND` | 404 | Inscription de formation introuvable |
| `TRAINING_PLAN_NOT_FOUND` | 404 | Plan de formation introuvable |
| `CERTIFICATION_NOT_FOUND` | 404 | Certification introuvable |
| `DISCIPLINARY_TYPE_NOT_FOUND` | 404 | Type de sanction introuvable |
| `DISCIPLINARY_RECORD_NOT_FOUND` | 404 | Dossier disciplinaire introuvable |
| `DISCIPLINARY_ATTACHMENT_NOT_FOUND` | 404 | Pièce jointe disciplinaire introuvable |
| `EVALUATION_ALREADY_COMPLETED` | 409 | Évaluation déjà clôturée |
| `ENROLLMENT_ALREADY_EXISTS` | 409 | Employé déjà inscrit à cette session |
| `DUPLICATE_TRAINING_PLAN` | 409 | Plan de formation déjà existant pour cette filiale/année |
| `INVALID_EVALUATION_STATUS_TRANSITION` | 422 | Transition de statut d'évaluation invalide |
| `INVALID_DISCIPLINARY_STATUS_TRANSITION` | 422 | Transition de statut disciplinaire invalide |
| `TRAINING_SESSION_FULL` | 422 | Capacité maximale de la session atteinte |
| `JOB_POSTING_NOT_FOUND` | 404 | Offre de poste introuvable |
| `CANDIDATE_NOT_FOUND` | 404 | Candidat introuvable |
| `INTERVIEW_NOT_FOUND` | 404 | Entretien introuvable |
| `INTERVIEW_FEEDBACK_NOT_FOUND` | 404 | Retour d'entretien introuvable |
| `INTERNSHIP_NOT_FOUND` | 404 | Convention de stage introuvable |
| `INTERNSHIP_EVALUATION_NOT_FOUND` | 404 | Évaluation de stage introuvable |
| `CANDIDATE_ALREADY_HIRED` | 409 | Le candidat a déjà été recruté |
| `DUPLICATE_INTERVIEW_FEEDBACK` | 409 | Retour déjà soumis pour cet entretien |
| `INVALID_CANDIDATE_STATUS_TRANSITION` | 422 | Transition de statut candidat invalide |
| `INVALID_INTERNSHIP_STATUS_TRANSITION` | 422 | Transition de statut stage invalide |
| `PAYROLL_ELEMENT_NOT_FOUND` | 404 | Élément de paie introuvable ou hors filiale |
| `RATE_LIMIT_EXCEEDED` | 429 | Trop de requêtes |
| `REPORT_GENERATION_ERROR` | 500 | Erreur lors de la génération d'un rapport (PDF/Excel/CSV) |
| `INTERNAL_ERROR` | 500 | Erreur serveur interne |

---

## 14. RBAC — Rôles & Permissions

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

### Matrice accès Phase 4 — Types de congés & Jours fériés

| Endpoint | `EMPLOYE` | `MANAGER` | `ADMIN_RH` | `SUPER_ADMIN` |
|---|---|---|---|---|
| GET /leave-types | ✅ | ✅ | ✅ | ✅ |
| GET /leave-types/{id} | ✅ | ✅ | ✅ | ✅ |
| POST /leave-types | ❌ | ❌ | ✅ | ✅ |
| PUT /leave-types/{id} | ❌ | ❌ | ✅ | ✅ |
| GET /holidays | ✅ | ✅ | ✅ | ✅ |
| GET /holidays/range | ✅ | ✅ | ✅ | ✅ |
| GET /holidays/{id} | ✅ | ✅ | ✅ | ✅ |
| POST /holidays | ❌ | ❌ | ✅ | ✅ |
| PUT /holidays/{id} | ❌ | ❌ | ✅ | ✅ |

### Matrice accès Phase 4 — Congés & Absences

| Endpoint | `EMPLOYE` | `MANAGER` | `RESP. FILIALE` | `ADMIN_RH` | `SUPER_ADMIN` |
|---|---|---|---|---|---|
| POST …/leaves (soumettre) | ✅ | ✅ | ✅ | ✅ | ✅ |
| DELETE …/leaves/{id} | ✅ (propre) | ❌ | ❌ | ✅ | ✅ |
| GET …/leaves/{id} | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET …/leaves (liste filiale) | ❌ | ❌ | ✅ | ✅ | ✅ |
| GET …/leaves/employees/{id} | ✅ (soi-même) | ✅ (équipe) | ✅ | ✅ | ✅ |
| GET …/leaves/pending/manager | ❌ | ✅ | ❌ | ✅ | ✅ |
| POST …/leaves/{id}/manager-approve | ❌ | ✅ | ❌ | ✅ | ✅ |
| POST …/leaves/{id}/manager-reject | ❌ | ✅ | ❌ | ✅ | ✅ |
| POST …/leaves/{id}/rh-approve | ❌ | ❌ | ❌ | ✅ | ✅ |
| POST …/leaves/{id}/rh-reject | ❌ | ❌ | ❌ | ✅ | ✅ |
| GET …/leaves/balances/{id} | ✅ (soi-même) | ✅ | ✅ | ✅ | ✅ |
| POST …/leaves/balances/credit | ❌ | ❌ | ❌ | ✅ | ✅ |

### Matrice accès Phase 4 — Pointage & Heures supp.

| Endpoint | `EMPLOYE` | `MANAGER` | `RESP. FILIALE` | `ADMIN_RH` | `SUPER_ADMIN` |
|---|---|---|---|---|---|
| POST …/timesheets/check-in | ✅ | ✅ | ✅ | ✅ | ✅ |
| POST …/timesheets/check-out | ✅ | ✅ | ✅ | ✅ | ✅ |
| PUT …/timesheets/admin | ❌ | ❌ | ❌ | ✅ | ✅ |
| GET …/timesheets/employees/{id}/date/{d} | ✅ (soi-même) | ✅ | ✅ | ✅ | ✅ |
| GET …/timesheets/employees/{id} | ✅ (soi-même) | ✅ | ✅ | ✅ | ✅ |
| GET …/timesheets (liste filiale) | ❌ | ❌ | ✅ | ✅ | ✅ |
| POST …/overtime (soumettre) | ✅ | ✅ | ✅ | ✅ | ✅ |
| GET …/overtime/{id} | ✅ (soi-même) | ✅ | ✅ | ✅ | ✅ |
| GET …/overtime (liste filiale) | ❌ | ✅ | ✅ | ✅ | ✅ |
| POST …/overtime/{id}/approve | ❌ | ✅ | ❌ | ✅ | ✅ |
| POST …/overtime/{id}/reject | ❌ | ✅ | ❌ | ✅ | ✅ |

### Isolation multi-filiale

- `SUPER_ADMIN` voit toutes les filiales
- Tous les autres rôles sont isolés à leur filiale (`filialeId` du token JWT)
- Toute requête cross-filiale retourne 403

---

## 15. Pagination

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

## 16. Headers obligatoires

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
