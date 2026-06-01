# Changelog

Toutes les modifications notables de ce projet sont documentées ici.

Format : [Semantic Versioning](https://semver.org/lang/fr/)
Convention commits : [Conventional Commits](https://www.conventionalcommits.org/)

---

## [Unreleased]

### En cours
- Phase 11 — Tests & correction des bugs

---

## [0.10.0] — 2026-06-01

### Phase 10 — DevOps, CI/CD & Documentation finale

#### Ajouté
- `Dockerfile` multi-stage optimisé (`maven:3.9-eclipse-temurin-21-alpine` → `eclipse-temurin:21-jre-alpine`) · user non-root · healthcheck actuator
- `docker-compose.yml` : profils Compose dev/prod séparés (mailhog + adminer sous `--profile dev`), SMTP configurable, variables requises avec message d'erreur explicite
- `docker-compose.override.yml` : auto-merge dev local (debug JVM port 5005, MailHog mémoire)
- `.dockerignore` : exclut `target/`, `.git/`, `.env`, logs, docs du build context
- `.env.example` : instructions génération `JWT_SECRET` et `APP_ENCRYPTION_KEY`, credentials nettoyés
- `.github/workflows/ci.yml` : CI GitHub Actions (compile + tests + JaCoCo + ArchUnit)
- `.github/workflows/release.yml` : Release Docker Hub multi-platform (linux/amd64 + linux/arm64) + GitHub Release avec JAR attaché
- `README.md` : badges CI/CD, liens corrects, vue d'ensemble complète
- `CHANGELOG.md` (ce fichier)
- `docs/architecture/architecture-overview.md`
- `docs/security/security-report.md`
- `docs/deploy/deployment-guide.md`
- `docs/deploy/docker-hub.md` : guide configuration secrets GitHub + publication Docker Hub
- `docs/api/api-guide.md`
- `docs/frontend/FRONTEND_TECHNICAL_GUIDE.md` : guide intégration TypeScript 200+ endpoints

#### Corrigé
- `pom.xml` : `testcontainers.version` corrigé `2.0.5` → `1.20.4`
- Sécurité : passwords hardcodés supprimés de `.env.example` et `docker-compose.yml`

---

## [0.9.0] — 2026-05-30

### Phase 9 — Audit, Webhooks, Paie-ready, Intégrations

#### Ajouté
- **Module 15 — Audit & Traçabilité** : export logs PDF/CSV, signature numérique des logs sensibles
- **Module 19 — Préparation Paie** : éléments variables (primes, retenues, avances), export données paie structuré
- **Module 20 — Intégrations & Webhooks** : catalogue d'événements, retry avec backoff exponentiel, journal des appels, import/export CSV employés (bulk)

---

## [0.8.0] — 2026-05-29

### Phase 8 — Dashboard, Rapports & Exports

#### Ajouté
- **Module 13 — Dashboard RH** : effectifs temps réel, taux de turnover, taux d'absentéisme, pyramide des âges, KPIs par filiale
- **Module 14 — Rapports & Exports** : registre unique du personnel, rapport mensuel RH, export PDF (iText), Excel (Apache POI), CSV, rapports planifiés cron-ready

---

## [0.7.0] — 2026-05-28

### Phase 7 — Notifications, Planning, Santé & Sécurité

#### Ajouté
- **Module 12 — Notifications & Alertes** : notifications in-app, SSE temps réel, templates par filiale, alertes automatiques RH (contrat expirant J-30/J-7, solde congés critique), webhook outbound
- **Module 17 — Santé & Sécurité au travail** : visites médicales, fiches de sécurité, alertes expiration visites, accidents de travail, déclarations d'inaptitude
- **Module 18 — Planning & Shifts** : plannings hebdomadaires, types de shifts configurables, détection conflits, lien automatique avec pointage

---

## [0.6.0] — 2026-05-27

### Phase 6 — Recrutement & Stagiaires

#### Ajouté
- **Module 9 — Recrutement** : offres de poste, pipeline candidats (sourcing → entretien → offre → onboarding), scoring, planification entretiens, feedback interviewers, base de talents, conversion candidat → employé
- **Module 7 — Stagiaires** : conventions de stage, suivi période, évaluations, attestations, conversion en employé

---

## [0.5.0] — 2026-05-27

### Phase 5 — Évaluations, Formations, Discipline

#### Ajouté
- **Module 5 — Évaluations & Objectifs** : évaluations périodiques, grilles de notation configurables, objectifs SMART, workflow de validation (manager → RH → direction), historique
- **Module 10 — Formations & Certifications** : catalogue formations, inscriptions, plan annuel, certifications (obtenues + expirations), coûts, ROI
- **Module 11 — Discipline & Sanctions** : types (avertissement, mise à pied, licenciement), workflow, pièces jointes, délais légaux, statistiques

---

## [0.4.0] — 2026-05-26

### Phase 4 — Congés, Absences & Pointage

#### Ajouté
- **Module 8 — Congés & Absences** : types configurables (annuel, maladie, maternité/paternité, deuil, sans solde), workflow complet (demande → manager → RH), soldes automatiques, jours fériés par filiale, calendrier équipe
- **Module 14 partiel — Pointage & Présence** : pointage quotidien, calcul retards, heures supplémentaires, QR code-ready

---

## [0.3.0] — 2026-05-26

### Phase 3 — Documents RH & Compétences

#### Ajouté
- **Module 3 — Documents RH** : upload sécurisé (validation type/taille), catégories (contrat, diplôme, CV, CNPS, certificat, sanction), versioning, archivage, accès contrôlé par rôle et filiale, port S3-ready, scan antivirus-ready
- **Module 4 — Compétences** : référentiel compétences (techniques, managériales, transversales), niveaux 1–5, scoring, compétences par poste, gap analysis automatique

---

## [0.2.0] — 2026-05-25

### Phase 2 — Personnel & Structure organisationnelle

#### Ajouté
- **Module 2 — Personnel** : CRUD employés complet, matricule auto (format configurable par filiale), types de contrat (CDI, CDD, stage, consultant), CNPS, historique de carrière, statuts, contacts d'urgence, informations bancaires (chiffrées AES-256-GCM)
- **Module 11 — Structure organisationnelle** : filiales CRUD, départements, postes, fiches de poste, organigramme (données hiérarchiques), historique restructurations

---

## [0.1.0] — 2026-05-24

### Phase 1 — Fondations

#### Ajouté
- Structure Maven multi-module (5 modules : domain, application, infrastructure, presentation, boot)
- Clean Architecture + Hexagonale (Ports & Adapters) avec règles ArchUnit
- Spring Boot 3.4.1 + PostgreSQL 15 + Redis 7
- Docker + docker-compose (app + postgres + redis + mailhog + adminer)
- Flyway migrations versionnées (`V1__init_schema.sql`)
- JWT access token (15 min) + Refresh Token (7 j, rotation automatique)
- RBAC complet : 7 rôles hiérarchiques + permissions granulaires
- `ApiResponse<T>` standardisé + `GlobalExceptionHandler`
- Rate limiting Bucket4j
- Logging structuré JSON (SLF4J + Logback)
- Swagger/OpenAPI 3 (Swagger UI sur `/swagger-ui.html`)
- Testcontainers (PostgreSQL pour tests d'intégration)
- ArchUnit (validation architecture en CI)
- `FRONTEND_CONTRACT.md` initial
- `docs/frontend/auth-guide.md`
- `docs/architecture/ADR-001` (Architecture hexagonale)
- `docs/architecture/ADR-002` (JWT + Refresh Token Family)

---

[Unreleased]: https://github.com/<org>/menko-rh/compare/v0.10.0...HEAD
[0.10.0]: https://github.com/<org>/menko-rh/compare/v0.9.0...v0.10.0
[0.9.0]: https://github.com/<org>/menko-rh/compare/v0.8.0...v0.9.0
[0.8.0]: https://github.com/<org>/menko-rh/compare/v0.7.0...v0.8.0
[0.7.0]: https://github.com/<org>/menko-rh/compare/v0.6.0...v0.7.0
[0.6.0]: https://github.com/<org>/menko-rh/compare/v0.5.0...v0.6.0
[0.5.0]: https://github.com/<org>/menko-rh/compare/v0.4.0...v0.5.0
[0.4.0]: https://github.com/<org>/menko-rh/compare/v0.3.0...v0.4.0
[0.3.0]: https://github.com/<org>/menko-rh/compare/v0.2.0...v0.3.0
[0.2.0]: https://github.com/<org>/menko-rh/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/<org>/menko-rh/releases/tag/v0.1.0
