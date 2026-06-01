# Rapport de Sécurité — Menko RH

**Version :** 0.10.0
**Date :** 2026-06-01
**Portée :** Backend API Spring Boot — toutes filiales Groupe Menko

---

## 1. Authentification

### 1.1 JWT (JSON Web Token)

| Paramètre | Valeur |
|---|---|
| Algorithme | HMAC-SHA256 (HS256) |
| Durée access token | 15 minutes |
| Durée refresh token | 7 jours |
| Stockage secret | Variable d'environnement `JWT_SECRET` (non committé) |
| Taille minimale secret | 64 caractères aléatoires (512 bits) |

Le JWT access token contient : `sub` (userId), `email`, `roles`, `permissions`, `filialeId`, `iat`, `exp`.

### 1.2 Refresh Token Family (rotation)

- Chaque refresh token est à usage unique (one-time use)
- À l'utilisation, un **nouveau** refresh token est émis et l'ancien est invalidé
- Si un refresh token déjà utilisé est présenté → **toute la famille est révoquée** (détection de vol)
- Les refresh tokens sont stockés en base avec hash BCrypt
- Révocation possible : logout, révocation manuelle admin, détection d'anomalie

### 1.3 Verrouillage de compte

- **5 tentatives** d'authentification échouées → compte verrouillé
- Déverrouillage automatique après **30 minutes**
- Déverrouillage manuel possible par `ADMIN_RH` ou `SUPER_ADMIN`
- Toutes les tentatives (réussies et échouées) sont loguées avec IP et user-agent

---

## 2. Autorisation (RBAC)

### 2.1 Rôles hiérarchiques

```
SUPER_ADMIN
  └── ADMIN_RH
        └── RESPONSABLE_FILIALE
              ├── DIRECTION
              ├── MANAGER
              └── AUDITEUR
                    └── EMPLOYE
```

| Rôle | Portée | Accès |
|---|---|---|
| `SUPER_ADMIN` | Toutes filiales | Accès total |
| `ADMIN_RH` | Une filiale | Gestion RH complète |
| `RESPONSABLE_FILIALE` | Une filiale | Lecture étendue + validations |
| `DIRECTION` | Une filiale | Tableaux de bord + rapports |
| `MANAGER` | Équipe directe | Gestion équipe + approbations |
| `AUDITEUR` | Une filiale | Lecture seule + logs |
| `EMPLOYE` | Propres données | Données personnelles uniquement |

### 2.2 Permissions granulaires

```
EMPLOYEE_READ          EMPLOYEE_WRITE         EMPLOYEE_DELETE
LEAVE_REQUEST_WRITE    LEAVE_APPROVE
DOCUMENT_UPLOAD        DOCUMENT_READ_SENSITIVE
PAYROLL_VIEW           PAYROLL_EXPORT
AUDIT_LOG_READ
REPORT_EXPORT_PDF      REPORT_EXPORT_EXCEL
WEBHOOK_MANAGE
SHIFT_MANAGE
RECRUITMENT_MANAGE     RECRUITMENT_VIEW
TRAINING_MANAGE
DISCIPLINE_MANAGE
HEALTH_MANAGE
```

### 2.3 Isolation multi-tenant

- Chaque requête vérifie que l'utilisateur appartient à la filiale demandée
- Filtrage automatique sur `filialeId` dans tous les repositories
- Un `MANAGER` ne voit que les employés de son équipe directe (`managerId = current`)
- Un `EMPLOYE` ne voit que ses propres données (`employeeId = current`)
- Seul `SUPER_ADMIN` peut effectuer des requêtes cross-filiales

---

## 3. Protection des données

### 3.1 Chiffrement au repos

| Données | Mécanisme |
|---|---|
| Mots de passe | BCrypt (strength 12) |
| Coordonnées bancaires | AES-256-GCM (clé via `APP_ENCRYPTION_KEY`) |
| Numéros administratifs sensibles | AES-256-GCM |
| Refresh tokens (base) | Hash SHA-256 |

La clé `APP_ENCRYPTION_KEY` est un secret externe (variable d'env, jamais en base ni en code).

### 3.2 Chiffrement en transit

- HTTPS obligatoire en production (terminaison TLS au niveau reverse proxy)
- L'application expose du HTTP en interne (8080) — le TLS est géré par Nginx/Caddy devant

### 3.3 Protection API

| Mécanisme | Détail |
|---|---|
| Rate limiting | Bucket4j — configurable par endpoint et par rôle |
| CORS | Origins configurées via `APP_CORS_ALLOWED_ORIGINS` |
| Headers sécurité | Spring Security defaults (X-Frame-Options, X-Content-Type-Options…) |
| IP Whitelisting | Préparé pour endpoints admin sensibles (configurable) |

---

## 4. Audit & Traçabilité

### 4.1 Journal d'audit métier

Toutes les modifications d'entités métier sont automatiquement loguées :

| Champ | Contenu |
|---|---|
| `actor` | ID + email de l'utilisateur |
| `action` | `CREATE`, `UPDATE`, `DELETE` |
| `entityType` | Type d'entité (Employee, Leave, Document…) |
| `entityId` | ID de l'entité modifiée |
| `oldValue` | JSON de l'état avant (serialisé) |
| `newValue` | JSON de l'état après |
| `ipAddress` | IP de la requête |
| `userAgent` | User-Agent du client |
| `timestamp` | Horodatage UTC |
| `filialeId` | Filiale concernée |

### 4.2 Journal de sécurité

- Toutes les connexions (réussies + échouées)
- Révocations de tokens
- Verrouillages de compte
- Tentatives d'accès non autorisées (403)
- Opérations sensibles (export paie, suppression employé…)

### 4.3 Rétention

- Logs d'audit : configurable (défaut 2 ans)
- Logs de sécurité : configurable (défaut 5 ans)
- Export possible en PDF/CSV pour audit externe

---

## 5. Gestion des secrets

### 5.1 Secrets jamais commités

```
JWT_SECRET              → variable d'environnement
APP_ENCRYPTION_KEY      → variable d'environnement
POSTGRES_PASSWORD       → variable d'environnement
REDIS_PASSWORD          → variable d'environnement
```

Le fichier `.env` est dans `.gitignore`. Seul `.env.example` (avec placeholders) est versionné.

### 5.2 Génération des secrets

```bash
# JWT_SECRET (minimum 64 caractères)
openssl rand -base64 64

# APP_ENCRYPTION_KEY (AES-256, 32 octets)
openssl rand -base64 32
```

### 5.3 Rotation des secrets

En production, la rotation nécessite :
1. Générer un nouveau `JWT_SECRET` → **tous les access tokens actifs sont invalidés** (pas les refresh tokens, car stockés en DB)
2. Générer une nouvelle `APP_ENCRYPTION_KEY` → script de migration des données chiffrées requis (non fourni — opération planifiée)

---

## 6. Infrastructure

### 6.1 Conteneur Docker

- Image basée sur `eclipse-temurin:21-jre-alpine` (JRE uniquement, sans JDK)
- Utilisateur non-root `menko` (UID applicatif dédié)
- `HEALTHCHECK` Docker natif (endpoint `/actuator/health`)
- JVM : `UseContainerSupport` + `MaxRAMPercentage=75.0`

### 6.2 Base de données

- PostgreSQL 15 avec mot de passe fort obligatoire
- Accès réseau interne Docker uniquement (pas de port exposé en production)
- Migrations gérées par Flyway (versionné, irréversible)
- Adminer (interface DB) désactivé en production

### 6.3 Redis

- Mot de passe obligatoire
- `maxmemory-policy: allkeys-lru` (protection contre l'épuisement mémoire)
- Accès réseau interne Docker uniquement

---

## 7. Fonctionnalités de sécurité future (MFA-ready)

L'infrastructure TOTP (Time-based One-Time Password) est préparée :
- Port `MfaPort` défini dans le domain
- Table `user_mfa_secrets` en base (Flyway migration incluse)
- Activation par utilisateur via flag `mfaEnabled`

L'activation MFA est une configuration à activer — le code n'est pas encore implémenté (Phase 11).

---

## 8. Checklist sécurité production

- [ ] `JWT_SECRET` généré avec `openssl rand -base64 64` (minimum 64 chars)
- [ ] `APP_ENCRYPTION_KEY` généré avec `openssl rand -base64 32`
- [ ] `POSTGRES_PASSWORD` changé (pas la valeur par défaut)
- [ ] `REDIS_PASSWORD` changé (pas la valeur par défaut)
- [ ] TLS/HTTPS configuré devant l'application (Nginx/Caddy/Traefik)
- [ ] `APP_TRUST_PROXY=true` si derrière un reverse proxy
- [ ] `APP_CORS_ALLOWED_ORIGINS` restreint aux origines légitimes
- [ ] Adminer désactivé ou restreint (accès IP interne uniquement)
- [ ] Logs exportés vers un système centralisé (ELK, Loki…)
- [ ] Backups PostgreSQL automatisés
- [ ] Rotation des refresh tokens activée (déjà le cas par défaut)
