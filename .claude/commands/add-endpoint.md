# Commande : Ajouter un endpoint

Ajoute un endpoint REST et met à jour le FRONTEND_CONTRACT.md.

## Paramètres

- **Description** : $ARGUMENTS (ex: `GET /api/v1/employees - Liste paginée des employés`)

## Étapes

### 1. Controller

Ajouter la méthode dans le controller approprié :

```java
@GetMapping
@Operation(
    summary = "...",
    description = "...",
    responses = {
        @ApiResponse(responseCode = "200", description = "..."),
        @ApiResponse(responseCode = "401", description = "Non authentifié"),
        @ApiResponse(responseCode = "403", description = "Droits insuffisants")
    }
)
@PreAuthorize("hasAnyRole('ADMIN_RH', 'SUPER_ADMIN')")
public ResponseEntity<ApiResponse<PageResponse<XxxResponse>>> list(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size,
    @RequestParam(defaultValue = "createdAt,desc") String sort
) {
    // appeler le UseCase
}
```

### 2. UseCase (si nouveau)

Ajouter la méthode au port entrant et l'implémenter.

### 3. DTO (si nouveau)

Créer les records Request/Response dans `menko-presentation/src/main/java/com/menko/rh/presentation/rest/dto/`.

### 4. FRONTEND_CONTRACT.md

Ajouter la section pour le nouvel endpoint :
- Méthode + URL
- Rôle requis
- Request body (si applicable)
- Response body exemple
- Codes d'erreur possibles

### 5. Test

Ajouter un test d'intégration dans le fichier `*IT.java` correspondant.

### 6. Validation

```bash
mvn clean test -pl menko-boot
```
