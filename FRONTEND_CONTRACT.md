# MENKO RH — Frontend Contract (Phase 2)

> **Document vivant.** Mis à jour à chaque phase.
> Version : `0.2.0` — Phase 2 Personnel & Structure organisationnelle
> Date : 2026-05-28

---

## Table des matières

1. [Base URL & Versioning](#1-base-url--versioning)
2. [Format des réponses](#2-format-des-réponses)
3. [Authentification](#3-authentification)
4. [Endpoints Phase 1](#4-endpoints-phase-1)
5. [Endpoints Phase 2](#5-endpoints-phase-2)
6. [Codes d'erreur](#6-codes-derreur)
7. [RBAC — Rôles & Permissions](#7-rbac--rôles--permissions)
8. [Pagination](#8-pagination)
9. [Headers obligatoires](#9-headers-obligatoires)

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

## 6. Codes d'erreur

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
| `USER_ALREADY_EXISTS` | 409 | Email déjà enregistré |
| `RATE_LIMIT_EXCEEDED` | 429 | Trop de requêtes |
| `INTERNAL_ERROR` | 500 | Erreur serveur interne |

---

## 7. RBAC — Rôles & Permissions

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

### Isolation multi-filiale

- `SUPER_ADMIN` voit toutes les filiales
- Tous les autres rôles sont isolés à leur filiale (`filialeId` du token JWT)
- Toute requête cross-filiale retourne 403

---

## 8. Pagination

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

## 9. Headers obligatoires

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
