# Commande : Créer un nouveau UseCase

Crée un UseCase complet en suivant l'architecture hexagonale du projet MENKO RH.

## Paramètres

- **Nom du UseCase** : $ARGUMENTS (ex: `ManageLeaveRequest`)
- **Module** : préciser dans le contexte (ex: `CONGES`, `PERSONNEL`, `DOCUMENTS`)

## Ce que tu dois créer

### 1. Port entrant (interface) — `menko-domain`

Fichier : `menko-domain/src/main/java/com/menko/rh/domain/port/in/{NomUseCase}.java`

```java
package com.menko.rh.domain.port.in;

public interface {NomUseCase} {
    // Définir les records Command et Result ici
    // Définir les méthodes du UseCase
}
```

### 2. Port sortant si nécessaire — `menko-domain`

Fichier : `menko-domain/src/main/java/com/menko/rh/domain/port/out/{NomRepository}Port.java`

### 3. Modèle domaine si nécessaire — `menko-domain`

Fichier : `menko-domain/src/main/java/com/menko/rh/domain/model/{NomModele}.java`

### 4. Implémentation UseCase — `menko-application`

Fichier : `menko-application/src/main/java/com/menko/rh/application/usecase/{NomUseCase}Impl.java`

```java
@Service
@Transactional
@RequiredArgsConstructor
public class {NomUseCase}Impl implements {NomUseCase} {
    // Injecter uniquement des ports (jamais de JPA repos directement)
}
```

### 5. Entité JPA — `menko-infrastructure`

Fichier : `menko-infrastructure/src/main/java/com/menko/rh/infrastructure/persistence/entity/{Nom}JpaEntity.java`

### 6. Repository JPA — `menko-infrastructure`

Fichier : `menko-infrastructure/src/main/java/com/menko/rh/infrastructure/persistence/repository/{Nom}JpaRepository.java`

### 7. Adapter — `menko-infrastructure`

Fichier : `menko-infrastructure/src/main/java/com/menko/rh/infrastructure/persistence/adapter/{Nom}RepositoryAdapter.java`

### 8. DTOs — `menko-presentation`

- `{Nom}Request.java` dans `dto/request/`
- `{Nom}Response.java` dans `dto/response/`

### 9. Controller — `menko-presentation`

Fichier : `menko-presentation/src/main/java/com/menko/rh/presentation/rest/controller/{Nom}Controller.java`

### 10. Migration Flyway — `menko-boot`

Fichier : `menko-boot/src/main/resources/db/migration/V{N}__add_{nom_table}.sql`

### 11. Tests

- Test unitaire UseCase avec Mockito
- Test intégration controller avec Testcontainers

### 12. FRONTEND_CONTRACT.md

Mettre à jour `FRONTEND_CONTRACT.md` avec les nouveaux endpoints.

## Règles absolues

- 0 logique métier dans le controller, les DTOs ou les entités JPA
- Le UseCase ne connaît que les ports (jamais les adapters directement)
- Les exceptions métier héritent de `DomainException`
- ArchUnit doit passer après la création
