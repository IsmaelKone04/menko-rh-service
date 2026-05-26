# Commande : Ajouter un module complet

Ajoute un module fonctionnel complet au projet MENKO RH.

## Paramètres

- **Nom du module** : $ARGUMENTS (ex: `Personnel`, `Conges`, `Documents`)

## Checklist complète

### Phase préparation

- [ ] Identifier les entités du domaine (modèles, value objects, exceptions)
- [ ] Lister tous les UseCases du module
- [ ] Définir les ports entrants et sortants
- [ ] Lister les endpoints REST et leurs droits RBAC
- [ ] Définir les tables de base de données et leurs relations
- [ ] Présenter le plan à l'utilisateur et attendre validation

### Phase implémentation (dans l'ordre)

1. **Domain** — modèles, value objects, exceptions
2. **Domain** — ports entrants (interfaces UseCases)
3. **Domain** — ports sortants (interfaces repositories)
4. **Application** — implémentations UseCases
5. **Infrastructure** — entités JPA
6. **Infrastructure** — repositories JPA
7. **Infrastructure** — adapters
8. **Flyway** — migration SQL versionnée (V{N}__add_{module}.sql)
9. **Presentation** — DTOs request/response
10. **Presentation** — MapStruct mappers
11. **Presentation** — Controllers avec @Operation Swagger
12. **Tests** — unitaires UseCases + intégration controllers

### Phase documentation

- [ ] Mettre à jour `FRONTEND_CONTRACT.md` avec tous les nouveaux endpoints
- [ ] Mettre à jour `docs/frontend/rbac-matrix.md`
- [ ] Créer/mettre à jour `docs/frontend/` guides si nécessaire

### Phase validation

```bash
mvn clean test
mvn clean verify
```

- [ ] Tous les tests passent
- [ ] ArchUnit valide l'architecture
- [ ] Swagger affiche les nouveaux endpoints
- [ ] Jacoco >= 80%

### Phase git

```bash
git add -A
git commit -m "feat({module}): implémentation module {Nom}"
git push origin dev
```
