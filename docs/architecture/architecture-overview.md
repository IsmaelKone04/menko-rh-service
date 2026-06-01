# Architecture Overview — Menko RH

## Diagramme général

```
┌──────────────────────────────────────────────────────────────────────┐
│                          CLIENTS EXTERNES                            │
│   Application Web (React)  ·  Mobile  ·  Partenaires API            │
└────────────────────────────────┬─────────────────────────────────────┘
                                 │ HTTPS / JWT
                                 ▼
┌──────────────────────────────────────────────────────────────────────┐
│  SPRING SECURITY FILTER CHAIN                                        │
│  JwtAuthenticationFilter → RateLimitingFilter → RBAC (Method Sec.)  │
└────────────────────────────────┬─────────────────────────────────────┘
                                 │
                                 ▼
┌──────────────────────────────────────────────────────────────────────┐
│  PRESENTATION  (menko-presentation)                                  │
│                                                                      │
│  ┌────────────────┐  ┌─────────────────┐  ┌──────────────────────┐  │
│  │   Controllers  │  │   DTOs          │  │   MapStruct          │  │
│  │  (REST @v1/)   │  │  Request/Resp.  │  │   Mappers            │  │
│  └───────┬────────┘  └─────────────────┘  └──────────────────────┘  │
│          │ Port In (interface UseCase)                               │
└──────────┼───────────────────────────────────────────────────────────┘
           │
           ▼
┌──────────────────────────────────────────────────────────────────────┐
│  APPLICATION  (menko-application)                                    │
│                                                                      │
│  ┌──────────────────────────────────────────────────────────────┐    │
│  │  UseCases                                                    │    │
│  │  EmployeeUseCase · LeaveUseCase · DocumentUseCase · …        │    │
│  │  (orchestration, validation métier, transactions)            │    │
│  └──────────────────────────────────────────────────────────────┘    │
│          │ Port Out (interface Repository / Service)                 │
└──────────┼───────────────────────────────────────────────────────────┘
           │
           ├──────────────────────────────────────────────────┐
           │                                                  │
           ▼                                                  ▼
┌──────────────────────────┐              ┌───────────────────────────┐
│  DOMAIN  (menko-domain)  │              │  INFRASTRUCTURE           │
│                          │              │  (menko-infrastructure)   │
│  Entités métier (pure)   │              │                           │
│  Value Objects           │  implémente  │  JPA Entities + Repos     │
│  Ports In/Out            │◄─────────────│  JWT Filter + TokenService│
│  Exceptions métier       │  les ports   │  Redis (sessions/cache)   │
│                          │              │  Mail (MailHog/SMTP)      │
│  0 dépendance framework  │              │  Storage (local/S3-ready) │
│                          │              │  Notification (SSE)       │
└──────────────────────────┘              │  Webhook (outbound)       │
                                          │  AuditLog adapter         │
                                          └───────────────┬───────────┘
                                                          │
                    ┌─────────────────────────────────────┤
                    │                                     │
                    ▼                                     ▼
          ┌──────────────────┐                 ┌──────────────────────┐
          │   PostgreSQL 15  │                 │     Redis 7          │
          │                  │                 │                      │
          │  - 40+ tables    │                 │  - Sessions actives  │
          │  - Flyway migr.  │                 │  - Refresh tokens    │
          │  - Audit logs    │                 │  - Rate limiting     │
          └──────────────────┘                 └──────────────────────┘
```

---

## Module menko-boot

```
menko-boot (Spring Boot Bootstrap)
├── Application.java           — Point d'entrée @SpringBootApplication
├── src/main/resources/
│   ├── application.yml        — Config principale
│   ├── application-dev.yml    — Profil dev (logs verbose, MailHog)
│   └── application-prod.yml   — Profil prod (logs JSON, pool DB élargi)
└── src/test/
    ├── ArchitectureTest.java  — ArchUnit (règles strictes)
    └── ...                    — Tests intégration Testcontainers
```

---

## Flux d'une requête (exemple : approbation congé)

```
POST /api/v1/leaves/{id}/approve
        │
        ▼
JwtAuthenticationFilter         ← extrait et valide le JWT
        │
        ▼
RateLimitingFilter              ← vérifie le bucket Bucket4j
        │
        ▼
LeaveController                 ← reçoit la requête, @PreAuthorize("LEAVE_APPROVE")
        │ appelle
        ▼
LeaveUseCase.approveLeave()     ← logique : solde dispo ? conflit ? notification ?
        │ via ports
        ├── LeaveRepository.findById()    → JPA adapter → PostgreSQL
        ├── EmployeeRepository.findById() → JPA adapter → PostgreSQL
        ├── LeaveRepository.save()        → JPA adapter → PostgreSQL
        ├── AuditLogPort.log()            → AuditLog adapter → PostgreSQL
        └── NotificationPort.send()       → Notification adapter → SSE + DB
        │
        ▼
LeaveController retourne ApiResponse<LeaveResponse>
```

---

## Isolation multi-tenant (filiale)

Chaque entité JPA contient un champ `filialeId`. Toutes les requêtes de lecture et d'écriture incluent un filtre automatique sur la filiale de l'utilisateur connecté, injecté via le `SecurityContextHolder`.

Seul `SUPER_ADMIN` peut interroger plusieurs filiales dans une même requête (paramètre `?filiale=ALL`).

---

## Décisions d'architecture (ADR)

| ADR | Décision | Statut |
|-----|----------|--------|
| [ADR-001](ADR-001-hexagonal-architecture.md) | Architecture hexagonale + Clean Architecture | Accepté |
| [ADR-002](ADR-002-jwt-refresh-token-family.md) | JWT + Refresh Token Family (rotation) | Accepté |

---

## Dépendances inter-modules

```
menko-boot
  └── menko-presentation
        └── menko-application
              └── menko-domain (aucune dépendance)
  └── menko-infrastructure
        └── menko-domain
```

La règle fondamentale : `menko-domain` n'a **aucune** dépendance vers les autres modules.  
ArchUnit vérifie cette règle à chaque build.
