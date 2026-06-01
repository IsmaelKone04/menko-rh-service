# MENKO RH — Guide technique d'intégration Frontend

> **Audience :** Développeurs frontend (React, Vue, Angular, React Native)
> **Version API :** 0.9.0 — Phases 1–9
> **Dernière mise à jour :** 2026-06-01

---

## Table des matières

1. [Démarrage rapide](#1-démarrage-rapide)
2. [Configuration du client HTTP](#2-configuration-du-client-http)
3. [Authentification — intégration complète](#3-authentification--intégration-complète)
4. [Catalogue complet des endpoints](#4-catalogue-complet-des-endpoints)
5. [Gestion des erreurs](#5-gestion-des-erreurs)
6. [Pagination](#6-pagination)
7. [Upload & téléchargement de fichiers](#7-upload--téléchargement-de-fichiers)
8. [Notifications temps réel (SSE)](#8-notifications-temps-réel-sse)
9. [Multitenancy & isolation par filiale](#9-multitenancy--isolation-par-filiale)
10. [Swagger / OpenAPI](#10-swagger--openapi)
11. [Environnements](#11-environnements)
12. [Checklist d'intégration](#12-checklist-dintégration)

---

## 1. Démarrage rapide

### Prérequis

```
API en cours d'exécution sur http://localhost:8080
Swagger UI : http://localhost:8080/swagger-ui.html
OpenAPI JSON : http://localhost:8080/v3/api-docs
```

### Premiers appels en 5 minutes

```bash
# 1. Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@menko-rh.com","password":"VOTRE_MOT_DE_PASSE_ADMIN"}'

# Réponse : { "data": { "accessToken": "eyJ...", "refreshToken": "..." } }

# 2. Appel authentifié
curl http://localhost:8080/api/v1/auth/me \
  -H "Authorization: Bearer eyJ..."

# 3. Liste des employés d'une filiale
curl "http://localhost:8080/api/v1/filiales/{filialeId}/employees?page=0&size=10" \
  -H "Authorization: Bearer eyJ..."
```

> Le `filialeId` de votre filiale est retourné dans la réponse du login sous `user.filialeId`.
> Pour `SUPER_ADMIN`, `filialeId` est `null` — toutes les filiales sont accessibles.

---

## 2. Configuration du client HTTP

### Axios — setup recommandé

```typescript
// src/lib/apiClient.ts
import axios, { AxiosInstance, AxiosError } from 'axios';

const BASE_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080';

// Stockage en mémoire (jamais localStorage pour l'accessToken)
let accessToken: string | null = null;

export function setAccessToken(token: string | null) {
  accessToken = token;
}

const api: AxiosInstance = axios.create({
  baseURL: `${BASE_URL}/api/v1`,
  headers: { 'Content-Type': 'application/json' },
  withCredentials: true, // nécessaire si refreshToken en HttpOnly cookie
});

// ── Intercepteur requête : injecte le Bearer token ──────────────────────────
api.interceptors.request.use((config) => {
  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`;
  }
  return config;
});

// ── Intercepteur réponse : refresh automatique si 401 ───────────────────────
let isRefreshing = false;
let pendingQueue: Array<{ resolve: (token: string) => void; reject: (err: unknown) => void }> = [];

function processQueue(error: unknown, token: string | null) {
  pendingQueue.forEach(({ resolve, reject }) =>
    error ? reject(error) : resolve(token!)
  );
  pendingQueue = [];
}

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const original = error.config as typeof error.config & { _retry?: boolean };

    if (error.response?.status === 401 && !original._retry) {
      if (isRefreshing) {
        // File d'attente : attendre que le refresh se termine
        return new Promise((resolve, reject) => {
          pendingQueue.push({
            resolve: (token) => {
              original.headers!.Authorization = `Bearer ${token}`;
              resolve(api(original));
            },
            reject,
          });
        });
      }

      original._retry = true;
      isRefreshing = true;

      try {
        // Le refreshToken est en HttpOnly cookie → pas besoin de le lire
        const { data } = await axios.post(`${BASE_URL}/api/v1/auth/refresh`, {}, {
          withCredentials: true,
        });
        const newToken: string = data.data.accessToken;
        setAccessToken(newToken);
        processQueue(null, newToken);
        original.headers!.Authorization = `Bearer ${newToken}`;
        return api(original);
      } catch (refreshError) {
        processQueue(refreshError, null);
        setAccessToken(null);
        // Rediriger vers /login
        window.location.href = '/login';
        return Promise.reject(refreshError);
      } finally {
        isRefreshing = false;
      }
    }

    return Promise.reject(error);
  }
);

export default api;
```

> **Si le refreshToken est en body** (pas cookie HttpOnly) — passez-le dans le body de `/auth/refresh` :
> ```typescript
> await axios.post(`${BASE_URL}/api/v1/auth/refresh`, { refreshToken: storedRefreshToken });
> ```

---

## 3. Authentification — intégration complète

### 3.1 Login

```typescript
// src/services/authService.ts
import api, { setAccessToken } from '@/lib/apiClient';

export interface LoginResult {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number; // secondes (900 = 15 min)
  user: {
    id: string;
    email: string;
    firstName: string;
    lastName: string;
    fullName: string;
    roles: string[];
    permissions: string[];
    filialeId: string | null;
    active: boolean;
  };
}

export async function login(email: string, password: string): Promise<LoginResult> {
  const { data } = await api.post('/auth/login', { email, password });
  const result: LoginResult = data.data;
  setAccessToken(result.accessToken);
  // Stocker le refreshToken en HttpOnly cookie (géré côté serveur)
  // ou en mémoire sécurisée si React Native
  return result;
}

export async function logout(): Promise<void> {
  await api.post('/auth/logout');
  setAccessToken(null);
}

export async function logoutAll(): Promise<void> {
  await api.post('/auth/logout-all');
  setAccessToken(null);
}

export async function getProfile() {
  const { data } = await api.get('/auth/me');
  return data.data;
}

export async function changePassword(currentPassword: string, newPassword: string) {
  await api.put('/auth/me/password', { currentPassword, newPassword });
}

export async function forgotPassword(email: string) {
  await api.post('/auth/forgot-password', { email });
}

export async function resetPassword(token: string, newPassword: string) {
  await api.post('/auth/reset-password', { token, newPassword });
}
```

### 3.2 Contenu du JWT (à décoder côté frontend)

```typescript
import { jwtDecode } from 'jwt-decode';

interface JwtPayload {
  sub: string;          // userId (UUID)
  email: string;
  roles: string[];      // ex: ["ADMIN_RH"]
  permissions: string[]; // ex: ["EMPLOYEE_READ", "EMPLOYEE_WRITE"]
  filialeId: string | null;
  exp: number;          // timestamp Unix
  iat: number;
}

export function decodeToken(token: string): JwtPayload {
  return jwtDecode<JwtPayload>(token);
}

export function isTokenExpired(token: string): boolean {
  const { exp } = decodeToken(token);
  return Date.now() >= exp * 1000;
}
```

### 3.3 Vérification des droits (helper)

```typescript
// src/hooks/usePermissions.ts
import { useAuthStore } from '@/store/authStore';

export function usePermissions() {
  const { user } = useAuthStore();

  return {
    hasRole: (role: string) => user?.roles.includes(role) ?? false,
    hasPermission: (perm: string) => user?.permissions.includes(perm) ?? false,
    hasAnyRole: (...roles: string[]) => roles.some(r => user?.roles.includes(r)),
    isSuperAdmin: () => user?.roles.includes('SUPER_ADMIN') ?? false,
    isAdminRh: () => user?.roles.includes('ADMIN_RH') ?? false,
  };
}

// Usage dans un composant :
// const { hasPermission, isSuperAdmin } = usePermissions();
// if (!hasPermission('EMPLOYEE_WRITE')) return <Forbidden />;
```

### 3.4 Durées des tokens

| Token | Durée | Stockage recommandé |
|---|---|---|
| `accessToken` | **15 minutes** | Variable en mémoire (jamais localStorage) |
| `refreshToken` | **7 jours** | HttpOnly Cookie (ou SecureStorage mobile) |

> Rotation automatique : chaque appel à `/auth/refresh` émet un nouveau `refreshToken` et révoque l'ancien.
> Si un token déjà révoqué est présenté → **toute la famille est révoquée** (protection contre le vol de token) → reconnexion obligatoire.

---

## 4. Catalogue complet des endpoints

> Référence rapide. Pour les payloads détaillés, consultez `FRONTEND_CONTRACT.md` ou le Swagger.
> **Convention URL :** `/api/v1/{module}`

### 4.1 Authentification & Profil

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| POST | `/auth/login` | Public | Connexion |
| POST | `/auth/refresh` | Public | Renouveler les tokens |
| POST | `/auth/logout` | Authentifié | Déconnexion (révoque token actif) |
| POST | `/auth/logout-all` | Authentifié | Déconnexion toutes sessions |
| GET | `/auth/me` | Authentifié | Profil utilisateur connecté |
| PUT | `/auth/me` | Authentifié | Modifier son profil |
| PUT | `/auth/me/password` | Authentifié | Changer son mot de passe |
| POST | `/auth/forgot-password` | Public | Demande réinitialisation |
| POST | `/auth/reset-password` | Public | Réinitialiser avec token email |
| GET | `/sessions` | Authentifié | Sessions actives |
| DELETE | `/sessions/{sessionId}` | Authentifié | Révoquer une session |

### 4.2 Administration utilisateurs

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| GET | `/admin/users` | ADMIN_RH, SUPER_ADMIN | Liste des utilisateurs |
| POST | `/admin/users` | ADMIN_RH, SUPER_ADMIN | Créer un utilisateur |
| GET | `/admin/users/{id}` | ADMIN_RH, SUPER_ADMIN | Détail utilisateur |
| PUT | `/admin/users/{id}` | ADMIN_RH, SUPER_ADMIN | Modifier un utilisateur |
| PUT | `/admin/users/{id}/activate` | ADMIN_RH, SUPER_ADMIN | Activer un compte |
| PUT | `/admin/users/{id}/deactivate` | ADMIN_RH, SUPER_ADMIN | Désactiver un compte |
| POST | `/admin/users/{id}/unlock` | ADMIN_RH, SUPER_ADMIN | Déverrouiller après tentatives échouées |
| GET | `/roles` | ADMIN_RH, SUPER_ADMIN | Liste des rôles disponibles |
| GET | `/mfa/status` | Authentifié | Statut MFA |
| POST | `/mfa/setup` | Authentifié | Initialiser TOTP |
| POST | `/mfa/verify` | Authentifié | Vérifier code TOTP |
| DELETE | `/mfa/disable` | Authentifié | Désactiver MFA |

### 4.3 Filiales

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| GET | `/filiales` | SUPER_ADMIN | Liste de toutes les filiales |
| POST | `/filiales` | SUPER_ADMIN | Créer une filiale |
| GET | `/filiales/{id}` | SUPER_ADMIN | Détail filiale |
| PUT | `/filiales/{id}` | SUPER_ADMIN | Modifier une filiale |
| DELETE | `/filiales/{id}` | SUPER_ADMIN | Supprimer une filiale |

### 4.4 Structure organisationnelle

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| GET | `/filiales/{filialeId}/departments` | Authentifié | Départements d'une filiale |
| POST | `/filiales/{filialeId}/departments` | ADMIN_RH, SUPER_ADMIN | Créer département |
| GET | `/filiales/{filialeId}/departments/{id}` | Authentifié | Détail département |
| PUT | `/filiales/{filialeId}/departments/{id}` | ADMIN_RH, SUPER_ADMIN | Modifier département |
| DELETE | `/filiales/{filialeId}/departments/{id}` | SUPER_ADMIN | Supprimer département |
| GET | `/filiales/{filialeId}/positions` | Authentifié | Postes d'une filiale |
| POST | `/filiales/{filialeId}/positions` | ADMIN_RH, SUPER_ADMIN | Créer poste |
| GET | `/filiales/{filialeId}/positions/{id}` | Authentifié | Détail poste |
| PUT | `/filiales/{filialeId}/positions/{id}` | ADMIN_RH, SUPER_ADMIN | Modifier poste |
| GET | `/filiales/{filialeId}/org-chart` | MANAGER+ | Organigramme |
| GET | `/filiales/{filialeId}/positions/{id}/required-skills` | Authentifié | Compétences requises pour un poste |
| PUT | `/filiales/{filialeId}/positions/{id}/required-skills` | ADMIN_RH, SUPER_ADMIN | Définir compétences requises |

### 4.5 Personnel (employés)

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| POST | `/filiales/{filialeId}/employees` | ADMIN_RH, SUPER_ADMIN | Créer un employé |
| GET | `/filiales/{filialeId}/employees` | MANAGER+ | Liste des employés |
| GET | `/filiales/{filialeId}/employees/{id}` | Authentifié* | Détail employé |
| PUT | `/filiales/{filialeId}/employees/{id}` | ADMIN_RH, SUPER_ADMIN | Modifier un employé |
| DELETE | `/filiales/{filialeId}/employees/{id}` | SUPER_ADMIN | Archiver un employé |
| POST | `/filiales/{filialeId}/employees/{id}/promote` | RESPONSABLE+ | Mutation / promotion |
| POST | `/filiales/{filialeId}/employees/{id}/transfer` | ADMIN_RH, SUPER_ADMIN | Transfert de filiale |
| POST | `/filiales/{filialeId}/employees/{id}/suspend` | RESPONSABLE+ | Suspendre |
| POST | `/filiales/{filialeId}/employees/{id}/terminate` | RESPONSABLE+ | Licencier |
| GET | `/filiales/{filialeId}/employees/{id}/career-history` | DIRECTION+ | Historique carrière |
| GET | `/filiales/{filialeId}/employees/{id}/emergency-contacts` | ADMIN_RH+ | Contacts urgence |
| POST | `/filiales/{filialeId}/employees/{id}/emergency-contacts` | ADMIN_RH+ | Ajouter contact urgence |
| GET | `/filiales/{filialeId}/employees/{id}/bank-accounts` | ADMIN_RH+ | Comptes bancaires (chiffrés) |
| POST | `/filiales/{filialeId}/employees/{id}/bank-accounts` | ADMIN_RH+ | Ajouter compte bancaire |
| POST | `/filiales/{filialeId}/employees/bulk-import` | ADMIN_RH, SUPER_ADMIN | Import CSV en masse |
| GET | `/filiales/{filialeId}/employees/bulk-export` | ADMIN_RH, SUPER_ADMIN | Export CSV |

> * EMPLOYE : peut consulter uniquement sa propre fiche.

**Paramètres de filtrage sur la liste :**
```
?search=dupont        → recherche nom/prénom/matricule
?departmentId=uuid    → filtrer par département
?status=ACTIF         → ACTIF, SUSPENDU, EN_CONGE, DEMISSIONNAIRE, LICENCIE
?contractType=CDI     → CDI, CDD, STAGE, CONSULTANT
?page=0&size=20
?sort=lastName,asc
```

### 4.6 Documents RH

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| POST | `/filiales/{filialeId}/employees/{employeeId}/documents` | ADMIN_RH+ | Upload document (multipart) |
| GET | `/filiales/{filialeId}/employees/{employeeId}/documents` | MANAGER+ | Lister documents |
| GET | `/filiales/{filialeId}/employees/{employeeId}/documents/{id}` | MANAGER+ | Détail document |
| GET | `/filiales/{filialeId}/employees/{employeeId}/documents/{id}/download` | RESPONSABLE+ | Télécharger fichier |
| DELETE | `/filiales/{filialeId}/employees/{employeeId}/documents/{id}` | ADMIN_RH+ | Archiver document |
| GET | `/documents/categories` | Authentifié | Catégories disponibles |

**Types MIME acceptés :** `application/pdf`, `application/vnd.openxmlformats-officedocument.wordprocessingml.document`, `image/jpeg`, `image/png`
**Taille max :** 10 Mo

### 4.7 Compétences

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| GET | `/skills` | Authentifié | Référentiel compétences |
| POST | `/skills` | ADMIN_RH, SUPER_ADMIN | Créer compétence |
| GET | `/skills/{id}` | Authentifié | Détail compétence |
| PUT | `/skills/{id}` | ADMIN_RH, SUPER_ADMIN | Modifier compétence |
| DELETE | `/skills/{id}` | SUPER_ADMIN | Supprimer compétence |
| GET | `/filiales/{filialeId}/employees/{id}/skills` | Authentifié* | Compétences employé |
| PUT | `/filiales/{filialeId}/employees/{id}/skills` | ADMIN_RH+ | Mettre à jour niveaux |
| GET | `/filiales/{filialeId}/employees/{id}/skills/gap` | MANAGER+ | Gap analysis vs poste |

**Niveaux :** `1` (débutant) → `5` (expert)

### 4.8 Congés & Absences

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| POST | `/filiales/{filialeId}/leaves` | Authentifié | Soumettre une demande |
| GET | `/filiales/{filialeId}/leaves` | Authentifié | Lister demandes |
| GET | `/filiales/{filialeId}/leaves/{id}` | Authentifié | Détail demande |
| PUT | `/filiales/{filialeId}/leaves/{id}/approve` | MANAGER, ADMIN_RH+ | Approuver |
| PUT | `/filiales/{filialeId}/leaves/{id}/reject` | MANAGER, ADMIN_RH+ | Refuser |
| PUT | `/filiales/{filialeId}/leaves/{id}/cancel` | Authentifié* | Annuler |
| GET | `/filiales/{filialeId}/leaves/balance/{employeeId}` | Authentifié* | Solde congés |
| GET | `/filiales/{filialeId}/leaves/calendar` | Authentifié | Calendrier absences |
| GET | `/filiales/{filialeId}/leave-types` | Authentifié | Types de congés |
| POST | `/filiales/{filialeId}/leave-types` | ADMIN_RH, SUPER_ADMIN | Créer type |
| PUT | `/filiales/{filialeId}/leave-types/{id}` | ADMIN_RH, SUPER_ADMIN | Modifier type |
| GET | `/filiales/{filialeId}/holidays` | Authentifié | Jours fériés |
| POST | `/filiales/{filialeId}/holidays` | ADMIN_RH, SUPER_ADMIN | Ajouter jour férié |
| DELETE | `/filiales/{filialeId}/holidays/{id}` | ADMIN_RH, SUPER_ADMIN | Supprimer jour férié |

**Statuts de demande :** `PENDING` → `APPROVED` / `REJECTED` / `CANCELLED`

### 4.9 Pointage & Présence

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| POST | `/filiales/{filialeId}/timesheets` | Authentifié | Créer/corriger pointage |
| GET | `/filiales/{filialeId}/timesheets` | Authentifié | Lister pointages |
| GET | `/filiales/{filialeId}/timesheets/{id}` | Authentifié | Détail pointage |
| PUT | `/filiales/{filialeId}/timesheets/{id}` | MANAGER, ADMIN_RH+ | Corriger pointage |
| GET | `/filiales/{filialeId}/timesheets/monthly-report` | MANAGER+ | Rapport mensuel |
| GET | `/filiales/{filialeId}/timesheets/overtime` | Authentifié | Heures supplémentaires |
| PUT | `/filiales/{filialeId}/timesheets/overtime/{id}/approve` | MANAGER, RESPONSABLE+ | Valider heures sup |

**Statuts pointage :** `PRESENT`, `ABSENT`, `LATE`, `HALF_DAY`, `ON_LEAVE`, `HOLIDAY`

### 4.10 Évaluations

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| POST | `/filiales/{filialeId}/evaluations` | MANAGER, ADMIN_RH+ | Créer évaluation |
| GET | `/filiales/{filialeId}/evaluations` | Authentifié | Lister évaluations |
| GET | `/filiales/{filialeId}/evaluations/{id}` | Authentifié | Détail évaluation |
| PUT | `/filiales/{filialeId}/evaluations/{id}` | MANAGER, ADMIN_RH+ | Modifier |
| POST | `/filiales/{filialeId}/evaluations/{id}/submit` | MANAGER, ADMIN_RH+ | Soumettre pour validation |
| POST | `/filiales/{filialeId}/evaluations/{id}/validate` | RESPONSABLE, ADMIN_RH+ | Valider (direction) |
| GET | `/evaluation-templates` | MANAGER+ | Grilles de notation |
| POST | `/evaluation-templates` | ADMIN_RH, SUPER_ADMIN | Créer grille |
| GET | `/filiales/{filialeId}/objectives` | Authentifié | Objectifs SMART |
| POST | `/filiales/{filialeId}/objectives` | Authentifié* | Créer objectif |
| PUT | `/filiales/{filialeId}/objectives/{id}/progress` | Authentifié* | Mettre à jour avancement |

### 4.11 Formations & Certifications

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| GET | `/training/catalogue` | Authentifié | Catalogue formations |
| POST | `/training/catalogue` | ADMIN_RH, SUPER_ADMIN | Créer formation |
| GET | `/training/catalogue/{id}` | Authentifié | Détail formation |
| PUT | `/training/catalogue/{id}` | ADMIN_RH, SUPER_ADMIN | Modifier |
| GET | `/training/sessions` | Authentifié | Sessions planifiées |
| POST | `/training/sessions` | ADMIN_RH, SUPER_ADMIN | Créer session |
| POST | `/filiales/{filialeId}/training/enrollments` | Authentifié* | S'inscrire à une formation |
| GET | `/filiales/{filialeId}/training/enrollments` | Authentifié | Mes inscriptions |
| PUT | `/filiales/{filialeId}/training/enrollments/{id}/complete` | ADMIN_RH+ | Marquer comme terminé |
| GET | `/training/annual-plan` | MANAGER+ | Plan de formation annuel |
| POST | `/training/annual-plan` | ADMIN_RH, SUPER_ADMIN | Créer plan |
| GET | `/filiales/{filialeId}/employees/{id}/certifications` | Authentifié | Certifications employé |
| POST | `/filiales/{filialeId}/employees/{id}/certifications` | ADMIN_RH+ | Ajouter certification |
| PUT | `/certifications/{id}` | ADMIN_RH+ | Modifier certification |

### 4.12 Discipline & Sanctions

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| GET | `/disciplinary-types` | DIRECTION+ | Types de sanctions |
| POST | `/disciplinary-types` | ADMIN_RH, SUPER_ADMIN | Créer type |
| POST | `/filiales/{filialeId}/employees/{id}/disciplinary-records` | ADMIN_RH, SUPER_ADMIN | Créer sanction |
| GET | `/filiales/{filialeId}/employees/{id}/disciplinary-records` | DIRECTION+ | Historique disciplinaire |
| GET | `/filiales/{filialeId}/disciplinary-records/{id}` | DIRECTION+ | Détail sanction |
| POST | `/filiales/{filialeId}/disciplinary-records/{id}/validate` | DIRECTION+ | Valider sanction |

**Types :** `AVERTISSEMENT`, `MISE_A_PIED`, `LICENCIEMENT`

### 4.13 Recrutement

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| GET | `/filiales/{filialeId}/job-postings` | MANAGER+ | Offres de poste |
| POST | `/filiales/{filialeId}/job-postings` | ADMIN_RH, SUPER_ADMIN | Créer offre |
| PUT | `/filiales/{filialeId}/job-postings/{id}` | ADMIN_RH, SUPER_ADMIN | Modifier offre |
| PUT | `/filiales/{filialeId}/job-postings/{id}/close` | ADMIN_RH, SUPER_ADMIN | Clôturer offre |
| POST | `/filiales/{filialeId}/candidates` | ADMIN_RH, SUPER_ADMIN | Créer candidat |
| GET | `/filiales/{filialeId}/candidates` | MANAGER+ | Pipeline candidats |
| GET | `/filiales/{filialeId}/candidates/{id}` | MANAGER+ | Détail candidat |
| PUT | `/filiales/{filialeId}/candidates/{id}/stage` | ADMIN_RH+ | Avancer dans le pipeline |
| POST | `/filiales/{filialeId}/interviews` | MANAGER, ADMIN_RH+ | Planifier entretien |
| GET | `/filiales/{filialeId}/interviews` | MANAGER+ | Liste entretiens |
| POST | `/filiales/{filialeId}/interviews/{id}/feedback` | MANAGER+ | Soumettre feedback |
| POST | `/filiales/{filialeId}/candidates/{id}/hire` | ADMIN_RH, SUPER_ADMIN | Convertir en employé |

**Étapes pipeline :** `SOURCING` → `ENTRETIEN_RH` → `ENTRETIEN_TECHNIQUE` → `OFFRE` → `ONBOARDING` / `REJETE`

### 4.14 Stagiaires

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| POST | `/filiales/{filialeId}/internships` | ADMIN_RH, SUPER_ADMIN | Créer convention de stage |
| GET | `/filiales/{filialeId}/internships` | MANAGER+ | Liste stagiaires |
| GET | `/filiales/{filialeId}/internships/{id}` | MANAGER+ | Détail stage |
| PUT | `/filiales/{filialeId}/internships/{id}` | ADMIN_RH, SUPER_ADMIN | Modifier |
| POST | `/filiales/{filialeId}/internships/{id}/evaluate` | MANAGER, ADMIN_RH+ | Évaluer le stagiaire |
| POST | `/filiales/{filialeId}/internships/{id}/convert-to-employee` | ADMIN_RH, SUPER_ADMIN | Embaucher |
| GET | `/filiales/{filialeId}/internships/{id}/certificate` | ADMIN_RH+ | Attestation de stage (PDF) |

### 4.15 Notifications

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| GET | `/notifications` | Authentifié | Mes notifications (paginées) |
| PUT | `/notifications/{id}/read` | Authentifié | Marquer comme lue |
| PUT | `/notifications/read-all` | Authentifié | Tout marquer comme lu |
| GET | `/notifications/unread-count` | Authentifié | Compteur non lues |
| GET | `/notifications/stream` | Authentifié | **SSE** — flux temps réel |
| GET | `/notifications/preferences` | Authentifié | Préférences |
| PUT | `/notifications/preferences` | Authentifié | Modifier préférences |
| GET | `/notification-templates` | ADMIN_RH+ | Templates |
| POST | `/notification-templates` | ADMIN_RH, SUPER_ADMIN | Créer template |
| PUT | `/notification-templates/{id}` | ADMIN_RH, SUPER_ADMIN | Modifier template |

### 4.16 Santé & Sécurité au travail

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| GET | `/filiales/{filialeId}/medical-visits` | Authentifié | Visites médicales |
| POST | `/filiales/{filialeId}/medical-visits` | ADMIN_RH, SUPER_ADMIN | Enregistrer visite |
| PUT | `/filiales/{filialeId}/medical-visits/{id}` | ADMIN_RH, SUPER_ADMIN | Modifier visite |
| GET | `/safety-sheets` | Authentifié | Fiches de sécurité |
| POST | `/safety-sheets` | ADMIN_RH, SUPER_ADMIN | Créer fiche |
| PUT | `/safety-sheets/{id}` | ADMIN_RH, SUPER_ADMIN | Modifier fiche |
| POST | `/filiales/{filialeId}/work-accidents` | Authentifié | Déclarer accident |
| GET | `/filiales/{filialeId}/work-accidents` | MANAGER+ | Liste accidents |
| PUT | `/filiales/{filialeId}/work-accidents/{id}` | ADMIN_RH, SUPER_ADMIN | Mettre à jour |

### 4.17 Planning & Shifts

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| GET | `/shift-types` | Authentifié | Types de shifts |
| POST | `/shift-types` | ADMIN_RH, SUPER_ADMIN | Créer type |
| PUT | `/shift-types/{id}` | ADMIN_RH, SUPER_ADMIN | Modifier type |
| GET | `/filiales/{filialeId}/schedules` | Authentifié | Plannings |
| POST | `/filiales/{filialeId}/schedules` | MANAGER, ADMIN_RH+ | Créer planning |
| PUT | `/filiales/{filialeId}/schedules/{id}` | MANAGER, ADMIN_RH+ | Modifier planning |
| GET | `/filiales/{filialeId}/schedules/conflicts` | MANAGER+ | Détecter conflits horaires |

### 4.18 Dashboard RH

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| GET | `/dashboard/stats` | MANAGER+ | KPIs généraux |
| GET | `/dashboard/headcount` | DIRECTION+ | Effectifs par filiale/département |
| GET | `/dashboard/turnover` | DIRECTION+ | Taux de turnover |
| GET | `/dashboard/absenteeism` | MANAGER+ | Taux d'absentéisme |
| GET | `/dashboard/age-pyramid` | DIRECTION+ | Pyramide des âges |
| GET | `/dashboard/alerts` | MANAGER+ | Alertes RH automatiques |

**Paramètre filiale (SUPER_ADMIN) :** `?filialeId=uuid`

### 4.19 Rapports & Exports

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| POST | `/reports/export` | DIRECTION+ | Générer rapport (PDF/Excel/CSV) |
| GET | `/reports/personnel-registry` | DIRECTION+ | Registre unique du personnel |
| GET | `/reports/monthly-hr` | DIRECTION+ | Rapport mensuel RH |
| GET | `/reports/leaves-summary` | MANAGER+ | Synthèse congés |
| GET | `/reports/discipline-report` | DIRECTION+ | Rapport disciplinaire |
| GET | `/reports/attendance` | MANAGER+ | Rapport présence |
| GET | `/reports/payroll-export` | ADMIN_RH, DIRECTION+ | Export données paie |

**Body `/reports/export` :**
```json
{
  "reportType": "PERSONNEL_REGISTRY",
  "format": "PDF",
  "filialeId": "uuid-optionnel",
  "dateFrom": "2025-01-01",
  "dateTo": "2025-12-31"
}
```
**Réponse :** `application/pdf`, `application/vnd.openxmlformats...` ou `text/csv` (binaire direct, pas de `ApiResponse` wrapper)

### 4.20 Audit & Traçabilité

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| GET | `/admin/audit/logs` | AUDITEUR, SUPER_ADMIN | Rechercher dans les logs |
| GET | `/admin/audit/export` | AUDITEUR, SUPER_ADMIN | Exporter logs (CSV) |

**Paramètres `/audit/logs` :**
```
?actorId=uuid
?action=EMPLOYEE_UPDATED
?entityType=Employee
?filialeId=uuid
?from=2025-01-01T00:00:00
?to=2025-12-31T23:59:59
?page=0&size=20
```

### 4.21 Éléments de paie

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| GET | `/filiales/{filialeId}/payroll-elements` | DIRECTION, ADMIN_RH+ | Lister éléments |
| POST | `/filiales/{filialeId}/payroll-elements` | ADMIN_RH, SUPER_ADMIN | Créer élément |
| PUT | `/filiales/{filialeId}/payroll-elements/{id}` | ADMIN_RH, SUPER_ADMIN | Modifier |
| DELETE | `/filiales/{filialeId}/payroll-elements/{id}` | SUPER_ADMIN | Supprimer |
| GET | `/filiales/{filialeId}/payroll-elements/export` | DIRECTION, ADMIN_RH+ | Export données paie |

**Types :** `PRIME`, `RETENUE`, `AVANCE`, `HEURES_SUP`, `INDEMNITE`

### 4.22 Webhooks

| Méthode | URL | Rôles | Description |
|---|---|---|---|
| GET | `/webhooks` | ADMIN_RH, SUPER_ADMIN | Liste des webhooks |
| POST | `/webhooks` | ADMIN_RH, SUPER_ADMIN | Créer webhook |
| PUT | `/webhooks/{id}` | ADMIN_RH, SUPER_ADMIN | Modifier |
| DELETE | `/webhooks/{id}` | ADMIN_RH, SUPER_ADMIN | Supprimer |
| GET | `/webhooks/{id}/deliveries` | ADMIN_RH, SUPER_ADMIN | Journal des livraisons |
| POST | `/webhooks/{id}/test` | ADMIN_RH, SUPER_ADMIN | Tester un webhook |
| GET | `/webhooks/events-catalog` | ADMIN_RH, SUPER_ADMIN | Catalogue des événements disponibles |

---

## 5. Gestion des erreurs

### Structure de toutes les erreurs

```typescript
interface ApiError {
  success: false;
  error: {
    code: string;          // Code machine (ex: "EMPLOYEE_NOT_FOUND")
    message: string;       // Message lisible
    details: Array<{       // Présent uniquement pour VALIDATION_ERROR
      field: string;
      message: string;
      rejectedValue?: unknown;
    }>;
    timestamp: string;     // ISO 8601
    path: string;          // URL de la requête
    requestId: string;     // UUID de traçabilité (pour le support)
  };
}
```

### Handler global recommandé

```typescript
// src/lib/errorHandler.ts
import { AxiosError } from 'axios';

export interface AppError {
  code: string;
  message: string;
  details?: Array<{ field: string; message: string }>;
  status: number;
  requestId?: string;
}

export function parseApiError(error: AxiosError): AppError {
  const status = error.response?.status ?? 0;
  const body = error.response?.data as any;

  if (body?.error) {
    return {
      code: body.error.code,
      message: body.error.message,
      details: body.error.details,
      status,
      requestId: body.error.requestId,
    };
  }

  // Erreur réseau ou timeout
  if (!error.response) {
    return { code: 'NETWORK_ERROR', message: 'Impossible de contacter le serveur', status: 0 };
  }

  return { code: 'UNKNOWN_ERROR', message: 'Une erreur inattendue est survenue', status };
}
```

### Codes d'erreur courants

| HTTP | Code | Cause | Action recommandée |
|---|---|---|---|
| 400 | `VALIDATION_ERROR` | Champ invalide ou manquant | Afficher les erreurs par champ |
| 401 | `TOKEN_EXPIRED` | accessToken expiré | Refresh automatique (voir §2) |
| 401 | `TOKEN_REVOKED` | refreshToken révoqué | Rediriger vers /login |
| 401 | `AUTHENTICATION_FAILED` | Email/mdp incorrect | Afficher message d'erreur |
| 403 | `ACCOUNT_LOCKED` | Trop de tentatives (5) | Afficher délai de déverrouillage |
| 403 | `ACCOUNT_INACTIVE` | Compte désactivé | Contacter un admin |
| 403 | `FORBIDDEN` | Permission insuffisante | Afficher page 403 |
| 403 | `FILIALE_ACCESS_DENIED` | Accès à une autre filiale | Ignorer ou rediriger |
| 404 | `*_NOT_FOUND` | Ressource inexistante | Afficher page 404 |
| 409 | `*_ALREADY_EXISTS` | Doublon (email, matricule...) | Afficher message de conflit |
| 413 | `FILE_TOO_LARGE` | Fichier > 10 Mo | Afficher limite de taille |
| 415 | `UNSUPPORTED_FILE_TYPE` | Format non accepté | Afficher types acceptés |
| 429 | `RATE_LIMIT_EXCEEDED` | Trop de requêtes | Attendre et réessayer |
| 500 | `INTERNAL_SERVER_ERROR` | Erreur serveur | Afficher `requestId` au support |

> La liste complète avec tous les codes est dans [`error-codes.md`](./error-codes.md).

---

## 6. Pagination

### Format de réponse paginée

```typescript
interface PageResponse<T> {
  content: T[];
  page: number;       // page courante (base 0)
  size: number;       // éléments par page
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
  sort: string;       // ex: "createdAt,desc"
}
```

### Paramètres de requête

```
?page=0          → numéro de page (base 0)
?size=20         → éléments par page (défaut: 20, max: 100)
?sort=lastName,asc
?sort=createdAt,desc
```

### Hook React — exemple

```typescript
// src/hooks/usePagination.ts
import { useState, useEffect } from 'react';
import api from '@/lib/apiClient';

export function usePagination<T>(url: string, params?: Record<string, unknown>) {
  const [data, setData] = useState<T[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(false);
  const size = 20;

  useEffect(() => {
    setLoading(true);
    api.get(url, { params: { ...params, page, size } })
      .then(({ data: res }) => {
        setData(res.data.content);
        setTotalPages(res.data.totalPages);
        setTotalElements(res.data.totalElements);
      })
      .finally(() => setLoading(false));
  }, [url, page, JSON.stringify(params)]);

  return { data, page, setPage, totalPages, totalElements, loading };
}
```

---

## 7. Upload & téléchargement de fichiers

### Upload document (multipart)

```typescript
// src/services/documentService.ts
import api from '@/lib/apiClient';

export async function uploadDocument(
  filialeId: string,
  employeeId: string,
  file: File,
  categoryId: string,
  description?: string
) {
  const form = new FormData();
  form.append('file', file);
  form.append('categoryId', categoryId);
  if (description) form.append('description', description);

  const { data } = await api.post(
    `/filiales/${filialeId}/employees/${employeeId}/documents`,
    form,
    { headers: { 'Content-Type': 'multipart/form-data' } }
  );
  return data.data;
}
```

### Téléchargement de fichier

```typescript
export async function downloadDocument(
  filialeId: string,
  employeeId: string,
  documentId: string,
  fileName: string
) {
  const response = await api.get(
    `/filiales/${filialeId}/employees/${employeeId}/documents/${documentId}/download`,
    { responseType: 'blob' }
  );

  const url = window.URL.createObjectURL(new Blob([response.data]));
  const link = document.createElement('a');
  link.href = url;
  link.setAttribute('download', fileName);
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);
}
```

### Téléchargement de rapports (PDF / Excel / CSV)

```typescript
export async function downloadReport(
  reportType: string,
  format: 'PDF' | 'EXCEL' | 'CSV',
  options: { filialeId?: string; dateFrom?: string; dateTo?: string }
) {
  const mimeTypes = {
    PDF: 'application/pdf',
    EXCEL: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    CSV: 'text/csv',
  };
  const extensions = { PDF: 'pdf', EXCEL: 'xlsx', CSV: 'csv' };

  const response = await api.post(
    '/reports/export',
    { reportType, format, ...options },
    { responseType: 'blob' }
  );

  const blob = new Blob([response.data], { type: mimeTypes[format] });
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.setAttribute('download', `rapport-${reportType.toLowerCase()}.${extensions[format]}`);
  document.body.appendChild(link);
  link.click();
  link.remove();
}
```

---

## 8. Notifications temps réel (SSE)

L'API expose un flux **Server-Sent Events** pour les notifications en temps réel.

### Connexion SSE

```typescript
// src/services/notificationStream.ts
const BASE_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080';

export function connectNotificationStream(
  accessToken: string,
  onNotification: (notification: NotificationPayload) => void,
  onError?: (err: Event) => void
): EventSource {
  // L'accessToken doit être passé en query param car EventSource
  // ne supporte pas les headers custom
  const url = `${BASE_URL}/api/v1/notifications/stream?token=${accessToken}`;
  const source = new EventSource(url);

  source.addEventListener('notification', (event: MessageEvent) => {
    const data: NotificationPayload = JSON.parse(event.data);
    onNotification(data);
  });

  source.addEventListener('heartbeat', () => {
    // ping serveur toutes les 30s — garder la connexion vivante
  });

  source.onerror = (err) => {
    onError?.(err);
    // Reconnexion automatique gérée par le navigateur
  };

  return source;
}

export function disconnectStream(source: EventSource) {
  source.close();
}
```

### Structure d'un événement de notification

```typescript
interface NotificationPayload {
  id: string;
  type: string;          // ex: "LEAVE_APPROVED", "CONTRACT_EXPIRING"
  title: string;
  body: string;
  link?: string;         // URL relative vers la ressource concernée
  read: boolean;
  createdAt: string;     // ISO 8601
  metadata?: Record<string, unknown>;
}
```

### Types d'événements disponibles

| Type | Déclencheur |
|---|---|
| `LEAVE_APPROVED` | Congé approuvé |
| `LEAVE_REJECTED` | Congé refusé |
| `LEAVE_PENDING` | Nouvelle demande (pour approbateurs) |
| `CONTRACT_EXPIRING` | Contrat expire dans 30 / 7 jours |
| `EVALUATION_SCHEDULED` | Évaluation planifiée |
| `DOCUMENT_UPLOADED` | Document uploadé |
| `ACCOUNT_LOCKED` | Compte verrouillé |
| `OVERTIME_APPROVED` | Heures sup validées |
| `MEDICAL_VISIT_EXPIRING` | Visite médicale à renouveler |
| `TRAINING_ENROLLED` | Inscription formation confirmée |

> Liste complète dans [`websocket-events.md`](./websocket-events.md).

### Hook React

```typescript
// src/hooks/useNotificationStream.ts
import { useEffect, useRef, useCallback } from 'react';
import { connectNotificationStream, disconnectStream } from '@/services/notificationStream';
import { useAuthStore } from '@/store/authStore';

export function useNotificationStream(onNotification: (n: NotificationPayload) => void) {
  const { accessToken } = useAuthStore();
  const sourceRef = useRef<EventSource | null>(null);

  const connect = useCallback(() => {
    if (!accessToken) return;
    sourceRef.current = connectNotificationStream(accessToken, onNotification);
  }, [accessToken, onNotification]);

  useEffect(() => {
    connect();
    return () => {
      if (sourceRef.current) disconnectStream(sourceRef.current);
    };
  }, [connect]);
}
```

---

## 9. Multitenancy & isolation par filiale

### Principe

Chaque utilisateur appartient à **une seule filiale** (encodée dans le JWT). Le backend filtre automatiquement toutes les données par filiale — le frontend n'a pas à gérer ce filtrage.

### Récupérer le `filialeId` courant

```typescript
// Disponible dans le JWT et dans la réponse /auth/me
const { filialeId } = useAuthStore(state => state.user);

// Construire les URLs dynamiquement
const employees = await api.get(`/filiales/${filialeId}/employees`);
```

### Cas du SUPER_ADMIN

Le `SUPER_ADMIN` a `filialeId: null` et peut accéder à toutes les filiales.

```typescript
// Switcher de filiale pour SUPER_ADMIN
const { isSuperAdmin } = usePermissions();

if (isSuperAdmin()) {
  // Afficher un sélecteur de filiale
  const filiales = await api.get('/filiales');
  // Utiliser l'ID choisi dans les requêtes
  const employees = await api.get(`/filiales/${selectedFilialeId}/employees`);
}
```

### Erreur `FILIALE_ACCESS_DENIED`

Si un utilisateur tente d'accéder à une autre filiale que la sienne → `403 FILIALE_ACCESS_DENIED`. Traiter comme une 403 normale.

---

## 10. Swagger / OpenAPI

### URLs

| URL | Description |
|---|---|
| `http://localhost:8080/swagger-ui.html` | Interface Swagger interactive |
| `http://localhost:8080/v3/api-docs` | Spécification OpenAPI JSON |
| `http://localhost:8080/v3/api-docs.yaml` | Spécification OpenAPI YAML |

### Importer dans Postman

1. Ouvrir Postman → **Import**
2. Coller l'URL : `http://localhost:8080/v3/api-docs`
3. Postman génère automatiquement toute la collection

### Authentification dans Swagger UI

1. Ouvrir `http://localhost:8080/swagger-ui.html`
2. Cliquer sur **Authorize** (icône cadenas)
3. Entrer : `Bearer eyJhbGciOiJIUzI1NiJ9...`
4. Tester les endpoints directement depuis l'interface

---

## 11. Environnements

| Environnement | Base URL | Notes |
|---|---|---|
| Développement local | `http://localhost:8080` | Docker Compose — `docker compose up -d` |
| Staging | `https://api-staging.menko-rh.com` | Données de test |
| Production | `https://api.menko-rh.com` | Données réelles |

### Variables d'environnement recommandées

```bash
# .env.local (exemple React / Vite)
VITE_API_URL=http://localhost:8080
VITE_APP_NAME=Menko RH
VITE_SSE_HEARTBEAT_INTERVAL=30000
```

### Headers communs à toutes les requêtes

```
Authorization: Bearer <accessToken>   # obligatoire pour les endpoints protégés
Content-Type: application/json        # pour les requêtes avec body JSON
X-Request-ID: <uuid>                  # optionnel — traçabilité côté frontend
```

---

## 12. Checklist d'intégration

### Configuration initiale
- [ ] `apiClient.ts` configuré avec intercepteur de refresh automatique
- [ ] Variables d'environnement définies (`VITE_API_URL`)
- [ ] Gestion centralisée des erreurs (`parseApiError`)
- [ ] Store d'authentification (`user`, `accessToken`, `filialeId`)

### Authentification
- [ ] Login / logout fonctionnels
- [ ] Refresh automatique transparent (intercepteur)
- [ ] Redirection vers /login sur 401 après refresh échoué
- [ ] `filialeId` récupéré et utilisé dans les URLs

### RBAC
- [ ] Rôles et permissions stockés dans le store
- [ ] Helper `usePermissions()` utilisé pour l'affichage conditionnel
- [ ] Pages protégées redirigent sur 403

### Données
- [ ] Pagination implémentée (paramètres `page`, `size`, `sort`)
- [ ] Upload fichiers avec `multipart/form-data`
- [ ] Téléchargement fichiers avec `responseType: 'blob'`
- [ ] SSE connecté et notifications affichées

### Qualité
- [ ] Tous les `requestId` loggués en cas d'erreur (pour le support)
- [ ] Déconnexion SSE propre au logout
- [ ] Timeout axios configuré (recommandé : 30 secondes)

---

> **Questions / support :** Ouvrir une issue sur le dépôt GitHub ou contacter l'équipe backend.
> **Swagger :** Toujours à jour — c'est la référence authoritative pour les payloads exacts.
