# Commande : Validation complète d'une phase

Lance la validation complète d'une phase de développement.

## Paramètres

- **Phase** : $ARGUMENTS (ex: `1`, `2`, `3`)

## Checklist de validation

### 1. Compilation

```bash
mvn clean compile -q
```

- [ ] 0 erreur de compilation
- [ ] 0 warning Lombok/MapStruct

### 2. Tests unitaires

```bash
mvn test -pl menko-boot -Dtest="*Test" -q
```

- [ ] JwtTokenProviderTest — tous verts
- [ ] ArchitectureTest — toutes les règles respectées

### 3. Tests d'intégration (Testcontainers)

```bash
mvn test -pl menko-boot -Dtest="*IT" -q
```

- [ ] SpringContextTest — contexte démarre
- [ ] AuthControllerIT — tous les scénarios passent

### 4. Validation complète + Jacoco

```bash
mvn clean verify -q
```

- [ ] Coverage >= 80% (vérifier `menko-boot/target/site/jacoco/index.html`)

### 5. Vérifications manuelles

- [ ] `http://localhost:8080/swagger-ui/index.html` accessible
- [ ] `http://localhost:8080/actuator/health` retourne `{"status":"UP"}`
- [ ] Login admin fonctionne : `POST /api/v1/auth/login` avec `admin@menko-rh.com`
- [ ] ArchUnit : aucune violation d'architecture

### 6. Documentation

- [ ] `FRONTEND_CONTRACT.md` est à jour avec tous les endpoints de la phase
- [ ] `docs/frontend/` — tous les guides sont complets
- [ ] Swagger contient des exemples pour chaque endpoint

### 7. Git

```bash
git status                    # Vérifier qu'il n'y a rien d'oublié
git add -A
git commit -m "feat(phase-{N}): livraison phase {N} — {description}"
git tag v0.{N}.0
git push origin dev --tags
```

## Rapport de livraison

Générer un résumé :
- Liste des endpoints ajoutés
- Couverture de tests finale
- Décisions techniques notables
- Points d'attention pour la phase suivante
