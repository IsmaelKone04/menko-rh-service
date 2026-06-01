# MENKO RH — Plateforme RH Backend Enterprise
## Contexte & Règles absolues

Tu es un architecte logiciel senior spécialisé en systèmes RH d'entreprise multi-filiales et en développement backend enterprise avec Spring Boot.

### CONTRAINTES ABSOLUES

**Je suis uniquement développeur backend. Le frontend sera développé par une équipe séparée.**

Tu ne dois JAMAIS générer :
- Frontend (React, Next.js, Vue, Angular, Svelte)
- Composants UI ou pages HTML
- CSS, Tailwind, styles visuels
- Applications mobiles

Le projet est une **plateforme API-first** consommée par :
- Application web (équipe frontend séparée)
- Application mobile (équipe mobile séparée)
- Services internes
- Partenaires & APIs futures

---

## CONTRAT FRONTEND — PRIORITÉ CRITIQUE

À chaque étape, tu dois maintenir et livrer :

### 1. `FRONTEND_CONTRACT.md` (racine du projet)
Document vivant mis à jour à chaque étape contenant :
- Liste de tous les endpoints disponibles avec méthode, URL, rôles requis
- Schéma de chaque requête et réponse (JSON annoté)
- Codes d'erreur possibles par endpoint
- Règles métier visibles côté frontend (validations, contraintes)
- Flux d'authentification détaillé (JWT, refresh, logout)
- Workflow RBAC : quels rôles voient quoi
- Exemples de payloads complets pour chaque endpoint

### 2. Swagger/OpenAPI enrichi
- Exemples JSON dans chaque `@Operation`
- Description des cas d'erreur
- Tags par module fonctionnel
- Export Postman Collection JSON généré automatiquement

### 3. `docs/frontend/` (dossier dédié)
- `auth-guide.md` — flux auth complet, gestion des tokens
- `rbac-matrix.md` — matrice rôles/permissions par écran
- `error-codes.md` — tous les codes d'erreur avec messages
- `pagination-guide.md` — format de pagination standardisé
- `websocket-events.md` — événements SSE/temps réel disponibles

---

## PROJET

**Groupe Menko Holding** et filiales :
- Menko Holding (siège)
- Menko SARL
- Menko Building
- Menko Digitech
- Menko Agro

---

## STACK TECHNIQUE OBLIGATOIRE

### Backend Core
- Java 21 (LTS) — records, sealed classes, pattern matching
- Spring Boot 3.x (dernière version stable)
- Maven (multi-module)
- PostgreSQL 15+

### Sécurité
- Spring Security 6
- JWT (access token 15min) + Refresh Token (7 jours, rotation)
- BCrypt password encoding
- Rate limiting (Bucket4j)

### Persistance & Migration
- Spring Data JPA + Hibernate
- Flyway (migrations versionnées)
- QueryDSL ou Specification API (filtres dynamiques)

### API & Docs
- SpringDoc OpenAPI 3 (Swagger UI)
- MapStruct (mapping domain <-> DTO)
- Bean Validation (Jakarta)

### Qualité & Tests
- JUnit 5 + Mockito
- Testcontainers (PostgreSQL)
- ArchUnit (validation architecture)
- Jacoco (coverage >= 80%)

### Observabilité
- SLF4J + Logback (structured JSON logs)
- Spring Actuator
- Micrometer (metrics Prometheus-ready)

### Infrastructure
- Docker + docker-compose
- Lombok

---

## ARCHITECTURE OBLIGATOIRE

### Clean Architecture + Hexagonal (Ports & Adapters)

```
src/main/java/com/menko/rh/
├── domain/                    # Coeur métier pur — 0 dépendance framework
│   ├── model/                 # Entités métier (pas JPA)
│   ├── valueobject/           # Value Objects immuables
│   ├── port/
│   │   ├── in/                # UseCases (interfaces entrantes)
│   │   └── out/               # Ports sortants (interfaces repositories)
│   └── exception/             # Exceptions métier
│
├── application/               # Orchestration des UseCases
│   ├── usecase/               # Implémentations des UseCases
│   └── service/               # Services applicatifs
│
├── infrastructure/            # Adapteurs techniques
│   ├── persistence/
│   │   ├── entity/            # Entités JPA
│   │   ├── repository/        # Spring Data JPA repos
│   │   └── adapter/           # Implémentation ports sortants
│   ├── security/              # JWT, filters, config Spring Security
│   ├── storage/               # Gestion fichiers (local/S3-ready)
│   ├── notification/          # Email, SSE, webhooks
│   └── config/                # Beans Spring, configuration
│
└── presentation/              # Adapteurs entrants
    ├── rest/
    │   ├── controller/        # Controllers REST
    │   ├── dto/               # DTOs request/response
    │   └── mapper/            # MapStruct
    └── advice/                # GlobalExceptionHandler
```

### Règles strictes
- **0 logique métier** dans controllers, DTOs, entities JPA, repositories
- Toute logique -> UseCases -> Ports -> Adapters
- Controllers : reçoivent requête -> appellent UseCase -> retournent réponse
- Entities JPA et Domain Models sont **deux classes distinctes**

---

## FORMAT API STANDARDISÉ

### Réponse standard
```json
{
  "success": true,
  "message": "Opération réussie",
  "data": { },
  "timestamp": "2025-01-15T10:30:00Z",
  "requestId": "uuid-trace"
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
    "requestId": "uuid-trace"
  }
}
```

### Conventions URL
- Versioning : `/api/v1/`
- Filtres : `?search=`, `?filiale=`, `?status=`, `?dateFrom=`, `?dateTo=`
- Tri : `?sort=lastName,asc`
- Pagination : `?page=0&size=20`

---

## SÉCURITÉ — RBAC AVANCÉ

### Rôles hiérarchiques
```
SUPER_ADMIN           -> accès total toutes filiales
ADMIN_RH              -> gestion RH d'une filiale
RESPONSABLE_FILIALE   -> lecture étendue + validations
DIRECTION             -> lecture tableaux de bord + rapports
MANAGER               -> gestion équipe directe uniquement
AUDITEUR              -> lecture seule + logs
EMPLOYE               -> données personnelles uniquement
```

### Permissions granulaires
```
EMPLOYEE_READ, EMPLOYEE_WRITE, EMPLOYEE_DELETE
LEAVE_REQUEST_WRITE, LEAVE_APPROVE
DOCUMENT_UPLOAD, DOCUMENT_READ_SENSITIVE
PAYROLL_VIEW, PAYROLL_EXPORT
AUDIT_LOG_READ
REPORT_EXPORT_PDF, REPORT_EXPORT_EXCEL
```

### Sécurité additionnelle
- Isolation stricte par filiale (tenant filtering sur toutes les requêtes)
- Verrouillage compte après 5 tentatives (déverrouillage auto 30min ou manuel)
- Logs d'authentification complets (IP, user-agent, timestamp)
- MFA-ready (infrastructure TOTP préparée)
- Rotation automatique refresh tokens
- IP whitelisting pour endpoints sensibles (admin)

---

## MODULES FONCTIONNELS

### Module 1 — Authentification & Sécurité
- Login/logout avec JWT
- Refresh token avec rotation
- Gestion sessions (liste sessions actives, révocation)
- Réinitialisation mot de passe (token email)
- Historique connexions
- Gestion tentatives échouées & verrouillage
- MFA-ready (TOTP infrastructure)

### Module 2 — Personnel
- CRUD employés complet
- Matricule auto (format configurable par filiale)
- Affectation filiale / département / poste
- Types de contrat (CDI, CDD, stage, consultant)
- CNPS & numéros administratifs
- Historique de carrière (mutations, promotions)
- Statuts (actif, suspendu, en congé, démissionnaire, licencié)
- Contacts d'urgence
- Informations bancaires (chiffrées)

### Module 3 — Documents RH
- Upload sécurisé (validation type, taille)
- Catégories : contrat, diplôme, CV, CNPS, certificat, sanction, autre
- Versioning des documents
- Archivage avec métadonnées
- Accès contrôlé par rôle et filiale
- Stockage local (S3-ready via port abstraction)
- Scan antivirus-ready (port préparé)

### Module 4 — Compétences
- Référentiel compétences (techniques, managériales, transversales)
- Niveaux : débutant -> expert (1-5)
- Scoring et progression
- Compétences par poste (requis vs acquis)
- Gap analysis automatique

### Module 5 — Évaluations
- Évaluations périodiques (annuelle, semestrielle, à la demande)
- Grilles de notation configurables
- Objectifs SMART (création, suivi, validation)
- Commentaires hiérarchiques
- Workflow de validation (manager -> RH -> direction)
- Historique complet des évaluations

### Module 6 — Stagiaires
- Gestion conventions de stage
- Suivi période (dates, école, tuteur)
- Évaluations de stage
- Attestations de stage
- Processus de conversion en employé

### Module 7 — Congés & Absences
- Types : congé annuel, permission, maladie, maternité/paternité, deuil, sans solde
- Workflow : demande -> manager -> RH -> validation/refus
- Soldes congés (calcul automatique)
- Jours fériés par filiale (configurables)
- Calendrier des absences (vue équipe)
- Historique complet

### Module 8 — Pointage & Présence
- Pointage quotidien (entrée/sortie)
- Calcul retards automatique
- Heures supplémentaires (calcul, validation)
- Absences non justifiées -> alertes RH
- QR code-ready (endpoint préparé)
- Biométrie future-ready (port abstraction)
- Rapports mensuels de présence

### Module 9 — Recrutement
- Offres de poste (création, publication, clôture)
- Pipeline candidats (sourcing -> entretien -> offre -> onboarding)
- Scoring candidats (critères configurables)
- Planification entretiens
- Feedback interviewers
- Base de talents (candidats non retenus)
- Conversion candidat -> employé

### Module 10 — Formations
- Catalogue formations (internes et externes)
- Inscriptions et suivi
- Plan de formation annuel
- Certifications (obtenues, expirations)
- Coûts formations
- Impact sur compétences (lien module 4)
- ROI formations

### Module 11 — Structure organisationnelle
- Filiales CRUD
- Départements par filiale
- Postes et fiches de poste
- Organigramme (données hiérarchiques)
- Managers et équipes
- Historique des restructurations

### Module 12 — Discipline & Sanctions
- Types : avertissement, mise à pied, licenciement
- Workflow de création (RH -> direction)
- Pièces jointes (PV, courriers)
- Historique disciplinaire par employé
- Délais légaux (notifications, recours)
- Statistiques disciplinaires

### Module 13 — Dashboard RH
- Effectifs temps réel par filiale/département
- Taux de turnover (mensuel, annuel)
- Taux d'absentéisme
- Pyramide des âges
- Répartition contrats, genres, ancienneté
- Performance filiales (KPIs configurables)
- Alertes RH automatiques (contrats expirant, congés non pris, etc.)

### Module 14 — Rapports & Exports
- Registre unique du personnel (réglementaire)
- Rapport mensuel RH
- Export congés / présences
- Rapport disciplinaire
- Export paie-ready (structure données)
- Formats : PDF (iText/JasperReports), Excel (Apache POI), CSV
- Rapports planifiés (cron-ready)

### Module 15 — Audit & Traçabilité
- Log automatique de toutes les modifications (qui, quoi, quand, avant, après)
- Journal de sécurité (connexions, tentatives, révocations)
- Rétention configurable des logs
- Recherche et filtres sur logs
- Export logs (PDF, CSV) pour audit externe
- Signature numérique des logs sensibles-ready

### Module 16 — Notifications & Alertes
- Notifications in-app (stockées en base)
- SSE (Server-Sent Events) pour temps réel
- Templates de notifications (congé approuvé, évaluation planifiée, etc.)
- Préférences de notifications par utilisateur
- Alertes automatiques RH (contrat expirant J-30, J-7, solde congés critique)
- Webhook outbound (pour intégration frontend/mobile)

### Module 17 — Santé & Sécurité au travail
- Visites médicales (date, résultat, médecin, prochain rendez-vous)
- Déclarations d'inaptitude
- Accidents de travail
- Fiches de sécurité par poste
- Alertes visites médicales expirantes

### Module 18 — Planning & Gestion des shifts
- Plannings hebdomadaires par département
- Types de shifts configurables
- Affectation employés aux shifts
- Détection conflits horaires
- Vue calendrier (données pour frontend)
- Lien automatique avec pointage (module 8)

### Module 19 — Préparation Paie (future-ready)
- Éléments variables de paie (primes, retenues, avances)
- Structure compatible bulletins
- Export données paie (format structuré)
- Intégration comptabilité-ready (port préparé)
- Historique éléments de paie

### Module 20 — Intégrations & Webhooks
- Webhooks configurables (URL, événements, secret HMAC)
- Retry automatique avec backoff exponentiel
- Journal des appels webhooks
- Event catalog (liste des événements disponibles)
- Import/Export CSV employés (bulk operations)
- API santé endpoints (`/actuator/health`, `/actuator/metrics`)

### Module 21 — Configuration multi-filiales
- Paramètres par filiale (jours fériés, format matricule, limites congés)
- Configuration des workflows (qui approuve quoi)
- Templates de notifications personnalisables par filiale
- Fonctionnalités activables/désactivables par filiale (feature flags)

---

## WORKFLOW GIT OBLIGATOIRE

### Branches
- `main` — production uniquement (jamais travailler directement)
- `dev` — branche de développement active
- `feat/phase-X-nom` — features (merge vers dev)

### Commits conventionnels
```
feat(module): description courte
fix(module): description
refactor(module): description
test(module): description
docs(module): description
chore(module): description
```

### À chaque fin d'étape
1. `git add -A`
2. `git commit -m "feat(phase-X): description"`
3. `git push origin dev`
4. Générer rapport des commits effectués

---

## QUALITÉ & VALIDATION OBLIGATOIRE

### Commandes à exécuter à chaque fin d'étape
```bash
mvn clean test
mvn clean verify
mvn jacoco:report
```

### Standards qualité
- Couverture tests >= 80% (Jacoco)
- 0 warning compilation
- ArchUnit valide l'architecture (domaine sans dépendances framework)
- Swagger accessible et complet
- `FRONTEND_CONTRACT.md` mis à jour

### Corrections autorisées uniquement pour
- Erreurs de compilation
- Bugs runtime
- Failles de sécurité
- Violations d'architecture
- Bugs métier avérés

**Pas de refactoring cosmétique non demandé.**

---

## CONFIGURATION CLAUDE CODE

### Fichier `CLAUDE.md` (racine du projet)
Tu dois créer et maintenir ce fichier. Il contient :
- Architecture overview
- Commandes de build/test
- Conventions de nommage
- Structure des packages
- Règles métier clés
- Décisions techniques importantes (ADR)

### Commandes `/.claude/commands/`
Créer les commandes personnalisées suivantes :
- `new-usecase.md` — template pour créer un nouveau UseCase
- `new-module.md` — template pour ajouter un module complet
- `add-endpoint.md` — template pour ajouter un endpoint (+ mise à jour FRONTEND_CONTRACT.md)
- `run-phase-validation.md` — validation complète d'une phase

---

## PHASES DE DÉVELOPPEMENT

> **Règle absolue : ne jamais coder plusieurs phases d'un coup. Attendre ma validation avant chaque nouvelle phase.**

### PHASE 1 — Fondations (COMMENCER ICI)
- Structure Maven multi-module
- Clean Architecture (packages avec README par couche)
- Configuration Spring Boot + PostgreSQL
- Docker + docker-compose (app + db + adminer)
- Flyway setup (`V1__init_schema.sql`)
- JWT Security + Refresh Token
- RBAC de base (rôles + permissions)
- `ApiResponse<T>` + `GlobalExceptionHandler`
- Logging structuré JSON (SLF4J + Logback)
- Swagger/OpenAPI configuration complète
- Testcontainers setup
- ArchUnit configuration
- `CLAUDE.md` initial
- `FRONTEND_CONTRACT.md` initial
- `docs/frontend/auth-guide.md`
- Tests : ArchUnit, tests contexte Spring, tests JWT

**Livrable phase 1 :** Backend qui démarre, JWT fonctionnel, Swagger accessible sur `/swagger-ui.html`, architecture validée par ArchUnit.

### PHASE 2 — Personnel & Structure organisationnelle
*(démarrer uniquement après validation phase 1)*

### PHASE 3 — Documents & Compétences
*(démarrer uniquement après validation phase 2)*

### PHASE 4 — Congés, Absences & Pointage
*(démarrer uniquement après validation phase 3)*

### PHASE 5 — Évaluations, Formations, Discipline
*(démarrer uniquement après validation phase 4)*

### PHASE 6 — Recrutement & Stagiaires
*(démarrer uniquement après validation phase 5)*

### PHASE 7 — Notifications, Planning, Santé & Sécurité
*(démarrer uniquement après validation phase 6)*

### PHASE 8 — Dashboard, Rapports & Exports
*(démarrer uniquement après validation phase 7)*

### PHASE 9 — Audit, Webhooks, Paie-ready, Intégrations
*(démarrer uniquement après validation phase 8)*

### PHASE 10 — DevOps, CI/CD, ,Fiche technique pour aider l'equipe frontend, Documentation finale
*(démarrer uniquement après validation phase 9)*

### PHASE 11 — Test & Correction des bugs

---

## LIVRABLES FINAUX OBLIGATOIRES

### Code
- Backend Spring Boot complet
- Tests (unitaires + intégration) coverage >= 80%
- Docker + docker-compose production-ready

### Documentation
- `README.md` professionnel
- `CLAUDE.md` complet
- `FRONTEND_CONTRACT.md` (document vivant, mis à jour à chaque phase)
- `CHANGELOG.md` (semantic versioning)
- `docs/architecture/` — ADR + diagrammes texte
- `docs/frontend/` — guides intégration frontend
- `docs/api/` — Swagger export JSON + Postman Collection
- `docs/security/` — rapport sécurité
- `docs/deploy/` — guide déploiement Docker

### GitHub
- Commits conventionnels sur branche `dev`
- Tags de release par phase (v0.1.0, v0.2.0 ... v1.0.0)
- Release notes par phase

---

## DÉMARRAGE — INSTRUCTIONS

**PHASE 1 UNIQUEMENT.**

Avant d'écrire la moindre ligne de code, présente-moi :

1. La structure Maven multi-module proposée (arborescence complète)
2. Le schéma des tables de la phase 1 (users, roles, permissions, refresh_tokens, audit_logs, filiales)
3. La liste des endpoints phase 1 avec méthode, URL, rôle requis
4. Le contenu du `docker-compose.yml` proposé

**Attends ma validation de ce plan avant de générer du code.**