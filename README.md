# Menko RH — Plateforme RH Enterprise

[![CI](https://github.com/IsmaelKone04/menko-rh-service/actions/workflows/ci.yml/badge.svg?branch=dev)](https://github.com/IsmaelKone04/menko-rh-service/actions/workflows/ci.yml)
[![Release](https://github.com/IsmaelKone04/menko-rh-service/actions/workflows/release.yml/badge.svg)](https://github.com/IsmaelKone04/menko-rh-service/actions/workflows/release.yml)
[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-brightgreen?logo=springboot)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-Proprietary-red)](LICENSE)

Backend API-first pour la gestion des ressources humaines du **Groupe Menko Holding** et ses 5 filiales.

## Vue d'ensemble

| Caractéristique | Détail |
|---|---|
| Architecture | Clean Architecture + Hexagonale (Ports & Adapters) |
| Stack | Java 21 · Spring Boot 3.4.1 · PostgreSQL 15 · Redis 7 |
| Modules fonctionnels | 21 modules (auth, personnel, congés, recrutement, évaluations…) |
| Sécurité | JWT (15 min) + Refresh Token (7 j, rotation) · RBAC 7 rôles |
| Multi-tenant | Isolation stricte par filiale sur toutes les requêtes |
| API | REST · Versioning `/api/v1/` · OpenAPI 3 (Swagger UI) |

## Filiales couvertes

- Menko Holding (siège)
- Menko SARL
- Menko Building
- Menko Digitech
- Menko Agro

---

## Structure Maven multi-module

```
menko-rh/
├── menko-domain/          # Cœur métier pur — 0 dépendance framework
├── menko-application/     # Orchestration des UseCases
├── menko-infrastructure/  # Adapteurs JPA, JWT, Mail, Redis, Storage
├── menko-presentation/    # Controllers REST + DTOs + Mappers
└── menko-boot/            # Bootstrap Spring Boot + tests d'intégration
```

---

## Prérequis

| Outil | Version minimale |
|---|---|
| Java | 21 (Temurin recommandé) |
| Maven | 3.9+ |
| Docker | 24+ |
| Docker Compose | v2 (plugin intégré) |
| PostgreSQL | 15+ (ou via Docker) |

---

## Démarrage rapide (Docker)

```bash
# 1. Cloner le projet
git clone https://github.com/IsmaelKone04/menko-rh-service.git
cd menko-rh-service

# 2. Configurer les variables d'environnement
cp .env.example .env

# Générer les clés secrètes (OBLIGATOIRE)
# Linux/macOS :
openssl rand -base64 64   # → JWT_SECRET
openssl rand -base64 32   # → APP_ENCRYPTION_KEY

# Remplir .env avec les valeurs générées
nano .env

# 3. Démarrer (PostgreSQL + Redis + MailHog + App)
docker compose up -d

# 4. Vérifier que l'API est disponible
curl http://localhost:8080/actuator/health
```

Swagger UI disponible sur : **http://localhost:8080/swagger-ui.html**

---

## Démarrage local (sans Docker pour l'app)

```bash
# Prérequis : PostgreSQL et Redis doivent tourner (via Docker ou local)
docker compose up -d postgres redis mailhog

# Compiler et démarrer
mvn clean package -DskipTests -pl menko-boot -am
java -jar menko-boot/target/menko-boot-*.jar \
  --spring.profiles.active=dev \
  --spring.datasource.url=jdbc:postgresql://localhost:5432/menko_rh \
  --spring.datasource.username=menko \
  --spring.datasource.password=menko_secret
```

---

## Commandes Maven utiles

```bash
# Compiler tous les modules
mvn compile -q

# Lancer les tests (requiert Docker pour Testcontainers)
mvn test

# Build complet avec vérifications
mvn clean verify

# Package JAR final (sans tests)
mvn clean package -DskipTests -pl menko-boot -am

# Rapport de couverture JaCoCo
mvn jacoco:report
# → menko-boot/target/site/jacoco/index.html
```

---

## Architecture

```
Requête HTTP
     │
     ▼
┌─────────────────────────────────────────────────────────┐
│  PRESENTATION (Controllers REST)                        │
│  DTO Request → UseCase → DTO Response                   │
└────────────────────────┬────────────────────────────────┘
                         │ Port In (interface)
                         ▼
┌─────────────────────────────────────────────────────────┐
│  APPLICATION (UseCases)                                 │
│  Orchestration · Validation métier · Transactions       │
└────────────────────────┬────────────────────────────────┘
                         │ Port Out (interface)
                         ▼
┌─────────────────────────────────────────────────────────┐
│  DOMAIN (Cœur métier pur)                               │
│  Entités · Value Objects · Règles métier · Exceptions   │
└─────────────────────────────────────────────────────────┘
                         ▲
                         │ Implémentation ports
┌─────────────────────────────────────────────────────────┐
│  INFRASTRUCTURE (Adapters)                              │
│  JPA · JWT · Redis · Mail · Storage · Notifications     │
└─────────────────────────────────────────────────────────┘
```

Les règles d'architecture sont vérifiées à chaque build par **ArchUnit**.

---

## Sécurité

| Mécanisme | Détail |
|---|---|
| Authentification | JWT access (15 min) + Refresh Token (7 j, rotation automatique) |
| Autorisation | RBAC 7 rôles hiérarchiques + permissions granulaires |
| Rate limiting | Bucket4j (configurable par endpoint) |
| Verrouillage compte | 5 tentatives → lock 30 min |
| Chiffrement | AES-256-GCM pour données sensibles (coordonnées bancaires) |
| Audit | Log automatique toutes modifications (qui · quoi · quand · avant/après) |
| Isolation tenant | Filiale vérifiée sur chaque requête |

Rôles : `SUPER_ADMIN` · `ADMIN_RH` · `RESPONSABLE_FILIALE` · `DIRECTION` · `MANAGER` · `AUDITEUR` · `EMPLOYE`

---

## Documentation

| Document | Contenu |
|---|---|
| [FRONTEND_CONTRACT.md](FRONTEND_CONTRACT.md) | Contrat API complet — endpoints, payloads, erreurs |
| [docs/frontend/auth-guide.md](docs/frontend/auth-guide.md) | Flux authentification JWT |
| [docs/frontend/rbac-matrix.md](docs/frontend/rbac-matrix.md) | Matrice rôles × endpoints |
| [docs/frontend/error-codes.md](docs/frontend/error-codes.md) | Tous les codes d'erreur |
| [docs/frontend/pagination-guide.md](docs/frontend/pagination-guide.md) | Format pagination standardisé |
| [docs/frontend/websocket-events.md](docs/frontend/websocket-events.md) | Événements SSE + webhooks |
| [docs/architecture/](docs/architecture/) | ADR + diagrammes |
| [docs/security/security-report.md](docs/security/security-report.md) | Rapport sécurité |
| [docs/deploy/deployment-guide.md](docs/deploy/deployment-guide.md) | Guide déploiement Docker |
| [docs/api/api-guide.md](docs/api/api-guide.md) | Export Swagger + Postman |
| [CHANGELOG.md](CHANGELOG.md) | Historique des versions |

---

## Variables d'environnement requises

| Variable | Obligatoire | Description |
|---|---|---|
| `JWT_SECRET` | Oui (prod) | Minimum 64 caractères aléatoires |
| `APP_ENCRYPTION_KEY` | Oui (prod) | Clé AES-256 en Base64 (32 octets) |
| `POSTGRES_PASSWORD` | Oui | Mot de passe PostgreSQL |
| `REDIS_PASSWORD` | Oui | Mot de passe Redis |

Voir [.env.example](.env.example) pour la liste complète.

---

## CI/CD

| Événement | Workflow | Action |
|---|---|---|
| Push/PR sur `dev`/`main` | [ci.yml](.github/workflows/ci.yml) | Compile · Tests · JaCoCo · ArchUnit |
| Tag `v*` | [release.yml](.github/workflows/release.yml) | Build JAR · Docker Hub push (amd64+arm64) · GitHub Release |

---

## Modules fonctionnels

| # | Module | Statut |
|---|---|---|
| 1 | Authentification & Sécurité | ✅ |
| 2 | Personnel | ✅ |
| 3 | Structure organisationnelle | ✅ |
| 4 | Documents RH | ✅ |
| 5 | Compétences | ✅ |
| 6 | Évaluations & Objectifs | ✅ |
| 7 | Stagiaires | ✅ |
| 8 | Congés & Absences | ✅ |
| 9 | Recrutement | ✅ |
| 10 | Formations & Certifications | ✅ |
| 11 | Discipline & Sanctions | ✅ |
| 12 | Notifications & Alertes SSE | ✅ |
| 13 | Santé & Sécurité au travail | ✅ |
| 14 | Pointage & Présence | ✅ |
| 15 | Audit & Traçabilité | ✅ |
| 16 | Paie (éléments variables) | ✅ |
| 17 | Webhooks & Intégrations | ✅ |
| 18 | Planning & Shifts | ✅ |
| 19 | Dashboard RH | ✅ |
| 20 | Rapports & Exports | ✅ |
| 21 | Configuration multi-filiales | ✅ |

---

## Licence

Propriétaire — Groupe Menko Holding. Tous droits réservés.
