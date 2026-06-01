# Docker Hub — Guide de publication

Ce document explique comment configurer les secrets GitHub pour que le workflow `release.yml` publie automatiquement l'image sur Docker Hub lors d'un tag de release.

---

## 1. Créer un token Docker Hub

1. Se connecter sur [hub.docker.com](https://hub.docker.com)
2. **Account Settings** → **Security** → **New Access Token**
3. Nom du token : `menko-rh-github-actions`
4. Permissions : **Read, Write, Delete**
5. Copier le token généré (affiché une seule fois)

---

## 2. Configurer les secrets GitHub

Dans le dépôt GitHub : **Settings** → **Secrets and variables** → **Actions** → **New repository secret**

| Secret | Valeur |
|---|---|
| `DOCKERHUB_USERNAME` | Ton nom d'utilisateur Docker Hub |
| `DOCKERHUB_TOKEN` | Le token généré à l'étape 1 |

---

## 3. Créer une release

```bash
# Sur la branche main, après fusion de dev
git checkout main
git merge dev --no-ff -m "chore(release): merge dev → main v1.0.0"
git push origin main

# Créer le tag — déclenche automatiquement release.yml
git tag v1.0.0
git push origin v1.0.0
```

Le workflow `release.yml` va alors :
1. Compiler le JAR (sans tests)
2. Builder l'image Docker (linux/amd64 + linux/arm64)
3. Pousser sur Docker Hub : `DOCKERHUB_USERNAME/menko-rh:1.0.0` et `DOCKERHUB_USERNAME/menko-rh:latest`
4. Créer une GitHub Release avec le JAR en pièce jointe

---

## 4. Utiliser l'image depuis Docker Hub

### Démarrage minimal (sans cloner le code)

```bash
# Récupérer les fichiers de configuration uniquement
curl -O https://raw.githubusercontent.com/IsmaelKone04/menko-rh-service/main/docker-compose.yml
curl -O https://raw.githubusercontent.com/IsmaelKone04/menko-rh-service/main/.env.example

# Configurer
cp .env.example .env
nano .env  # Remplir JWT_SECRET, APP_ENCRYPTION_KEY, APP_ADMIN_PASSWORD

# Démarrer (Docker Hub pull automatique)
docker compose up -d
```

### Mettre à jour vers une nouvelle version

```bash
# Télécharger la nouvelle image
docker compose pull app

# Redémarrer (zero-downtime si plusieurs répliques, sinon bref arrêt)
docker compose up -d --no-deps app
```

---

## 5. Convention de tags

| Tag | Signification |
|---|---|
| `latest` | Dernière version stable |
| `1.0.0` | Version exacte |
| `1.0` | Dernière patch de la série 1.0.x |
| `1.0.0-rc.1` | Release candidate (prerelease) |

Les tags `rc.*`, `alpha.*`, `beta.*` sont marqués comme **prerelease** sur GitHub et ne mettent pas à jour `latest` sur Docker Hub.

---

## 6. Variables d'image

L'image expose les variables d'environnement suivantes (toutes configurables via `.env`) :

| Variable | Obligatoire | Défaut |
|---|---|---|
| `JWT_SECRET` | **Oui** | — (erreur si absent) |
| `APP_ENCRYPTION_KEY` | **Oui** | — (erreur si absent) |
| `APP_ADMIN_PASSWORD` | **Oui** | — (erreur si absent) |
| `SPRING_DATASOURCE_URL` | **Oui** | `jdbc:postgresql://postgres:5432/menko_rh` |
| `SPRING_DATASOURCE_USERNAME` | Non | `menko` |
| `SPRING_DATASOURCE_PASSWORD` | Non | `menko_secret` |
| `SPRING_DATA_REDIS_HOST` | Non | `redis` |
| `SPRING_DATA_REDIS_PASSWORD` | Non | `redis_secret` |
| `SPRING_PROFILES_ACTIVE` | Non | `prod` |
| `APP_CORS_ALLOWED_ORIGINS` | Non | `http://localhost:3000` |

Voir [.env.example](../../.env.example) pour la liste complète.
