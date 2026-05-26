# ADR-001 — Architecture Hexagonale (Ports & Adapters)

**Date :** 2026-05-26
**Statut :** Accepté
**Décideur :** Équipe Menko Digitech

---

## Contexte

La plateforme RH Menko doit gérer 20+ modules fonctionnels sur 5 filiales avec des règles métier complexes (RBAC multi-tenant, workflows d'approbation, audit complet). Elle sera consommée par une application web, une application mobile et des API partenaires.

## Décision

Adopter l'**architecture hexagonale (Ports & Adapters)** combinée avec les principes de **Clean Architecture** dans une structure **Maven multi-module**.

```
menko-domain        ← Cœur métier pur (0 dépendance framework)
menko-application   ← Orchestration UseCases
menko-infrastructure← Adapteurs techniques (JPA, JWT, Mail, Redis)
menko-presentation  ← Adapteurs entrants (REST Controllers)
menko-boot          ← Bootstrap Spring Boot
```

## Conséquences positives

- **Testabilité** : le domain est testable sans Spring, sans DB, sans réseau
- **Évolutivité** : remplacer PostgreSQL par MongoDB = changer uniquement les adapters
- **Isolation** : les règles métier ne dépendent jamais de Spring Security, JPA ou HTTP
- **ArchUnit** : les règles d'architecture sont vérifiées à chaque build (CI)
- **Onboarding** : un développeur comprend immédiatement où mettre une nouvelle règle

## Conséquences négatives

- Plus de code initial (interfaces + implémentations séparées)
- Mapping domain model ↔ JPA entity ↔ DTO (3 représentations)
- Courbe d'apprentissage pour les développeurs habitués au CRUD Spring classique

## Alternatives écartées

- **Architecture en couches classique (Controller → Service → Repository)** : trop fragile pour 20 modules et règles RBAC complexes, logique métier tend à fuir dans les services
- **CQRS + Event Sourcing** : complexité non justifiée en phase initiale (peut être ajouté en phase 9+)

## Règles d'architecture enforced par ArchUnit

1. `domain` ne dépend pas de Spring, JPA, ou des couches supérieures
2. `application` ne dépend pas de `infrastructure` ou `presentation`
3. Les controllers ne touchent jamais les repositories JPA directement
4. Les ports (interfaces) sont dans `domain.port.in` et `domain.port.out`
5. Les entités JPA (`@Entity`) sont uniquement dans `infrastructure`
