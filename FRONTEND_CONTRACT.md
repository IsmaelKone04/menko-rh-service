# MENKO RH — Frontend Contract (Phase 1)

> **Document vivant.** Mis à jour à chaque phase.
> Version : `0.1.0` — Phase 1 Fondations
> Date : 2026-05-26

---

## Table des matières

1. [Base URL & Versioning](#1-base-url--versioning)
2. [Format des réponses](#2-format-des-réponses)
3. [Authentification](#3-authentification)
4. [Endpoints Phase 1](#4-endpoints-phase-1)
5. [Codes d'erreur](#5-codes-derreur)
6. [RBAC — Rôles & Permissions](#6-rbac--rôles--permissions)
7. [Pagination](#7-pagination)
8. [Headers obligatoires](#8-headers-obligatoires)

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

## 5. Codes d'erreur

| Code | HTTP | Description |
|---|---|---|
| `VALIDATION_ERROR` | 400 | Erreur de validation des champs |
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
| `USER_ALREADY_EXISTS` | 409 | Email déjà enregistré |
| `RATE_LIMIT_EXCEEDED` | 429 | Trop de requêtes |
| `INTERNAL_ERROR` | 500 | Erreur serveur interne |

---

## 6. RBAC — Rôles & Permissions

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

## 7. Pagination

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

## 8. Headers obligatoires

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
