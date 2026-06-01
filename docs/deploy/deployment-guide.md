# Guide de Déploiement — Menko RH

**Stack :** Docker Compose · PostgreSQL 15 · Redis 7 · Spring Boot 3.4.1

---

## Prérequis

| Outil | Version | Notes |
|---|---|---|
| Docker | 24+ | |
| Docker Compose | v2 (plugin) | `docker compose` (sans tiret) |
| RAM | 2 Go minimum | 4 Go recommandé en production |
| Disque | 10 Go minimum | Pour données PostgreSQL + storage |

---

## 1. Déploiement initial

### 1.1 Récupérer le projet

```bash
git clone https://github.com/IsmaelKone04/menko-rh-service.git
cd menko-rh-service
```

Ou via l'image Docker Hub précompilée (sans cloner le code) :

```bash
# Télécharger uniquement les fichiers de configuration
curl -O https://raw.githubusercontent.com/IsmaelKone04/menko-rh-service/main/docker-compose.yml
curl -O https://raw.githubusercontent.com/IsmaelKone04/menko-rh-service/main/.env.example

# Docker Hub pull automatique au premier docker compose up
# L'image : ismaelkone/menko-rh:latest (configurable via DOCKERHUB_USERNAME dans release.yml)
```

### 1.2 Configurer les secrets

```bash
cp .env.example .env

# Générer les secrets obligatoires
JWT_SECRET=$(openssl rand -base64 64)
APP_ENCRYPTION_KEY=$(openssl rand -base64 32)

# Éditer .env et renseigner les valeurs
nano .env
```

Variables **obligatoires** à changer dans `.env` :

```env
POSTGRES_PASSWORD=<mot_de_passe_fort>
REDIS_PASSWORD=<mot_de_passe_fort>
JWT_SECRET=<résultat openssl rand -base64 64>
APP_ENCRYPTION_KEY=<résultat openssl rand -base64 32>
APP_FRONTEND_URL=https://app.menko-rh.com
APP_CORS_ALLOWED_ORIGINS=https://app.menko-rh.com
```

### 1.3 Démarrer

```bash
# Mode production (utilise docker-compose.yml uniquement)
docker compose -f docker-compose.yml up -d

# Vérifier que tout est démarré
docker compose ps
docker compose logs app --tail=50
```

### 1.4 Vérifier la santé

```bash
curl http://localhost:8080/actuator/health
# → {"status":"UP","components":{"db":{"status":"UP"},"redis":{"status":"UP"}}}
```

---

## 2. Développement local

```bash
# Mode dev : utilise docker-compose.yml + docker-compose.override.yml (auto-merge)
docker compose up -d

# Logs en temps réel
docker compose logs -f app

# Port debug JVM disponible sur 5005 (override dev)
# Connecter IntelliJ/VSCode via Remote JVM Debug → localhost:5005
```

Le profil `dev` active :
- Logs verbose (DEBUG)
- MailHog pour les emails (http://localhost:8025)
- Port JVM debug 5005
- Adminer (http://localhost:8888)

---

## 3. Mise à jour

### 3.1 Via image Docker (production recommandée)

```bash
# Tirer la nouvelle image
docker compose pull app

# Redémarrer avec zero-downtime (si 1 seul conteneur, il y a un bref downtime)
docker compose up -d --no-deps app

# Vérifier les logs post-démarrage
docker compose logs app --tail=100
```

### 3.2 Via build local

```bash
# Compiler le JAR
mvn clean package -DskipTests -pl menko-boot -am

# Reconstruire l'image et redémarrer
docker compose build app
docker compose up -d --no-deps app
```

### 3.3 Flyway (migrations automatiques)

Les migrations Flyway s'exécutent **automatiquement** au démarrage de l'application.  
En cas de migration échouée, l'application ne démarre pas (comportement voulu).

Pour vérifier l'état des migrations :
```bash
docker compose exec postgres psql -U menko -d menko_rh -c "SELECT version, description, success FROM flyway_schema_history ORDER BY installed_on;"
```

---

## 4. Configuration de production

### 4.1 Reverse proxy (Nginx)

```nginx
server {
    listen 443 ssl http2;
    server_name api.menko-rh.com;

    ssl_certificate     /etc/letsencrypt/live/api.menko-rh.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/api.menko-rh.com/privkey.pem;

    location / {
        proxy_pass         http://127.0.0.1:8080;
        proxy_set_header   Host              $host;
        proxy_set_header   X-Real-IP         $remote_addr;
        proxy_set_header   X-Forwarded-For   $proxy_add_x_forwarded_for;
        proxy_set_header   X-Forwarded-Proto $scheme;

        # SSE (Server-Sent Events) — désactiver le buffering
        proxy_buffering    off;
        proxy_cache        off;
        proxy_read_timeout 3600s;
    }
}
```

Dans `.env`, activer : `APP_TRUST_PROXY=true`

### 4.2 Variables d'environnement production recommandées

```env
SPRING_PROFILES_ACTIVE=prod
APP_TRUST_PROXY=true
APP_CORS_ALLOWED_ORIGINS=https://app.menko-rh.com,https://admin.menko-rh.com

# SMTP réel (remplace MailHog)
SPRING_MAIL_HOST=smtp.example.com
SPRING_MAIL_PORT=587
SPRING_MAIL_USERNAME=no-reply@menko-rh.com
SPRING_MAIL_PASSWORD=<smtp_password>
```

---

## 5. Opérations courantes

### Sauvegarder la base de données

```bash
docker compose exec postgres pg_dump -U menko menko_rh | gzip > backup_$(date +%Y%m%d_%H%M%S).sql.gz
```

### Restaurer une sauvegarde

```bash
gunzip -c backup_20260601_120000.sql.gz | docker compose exec -T postgres psql -U menko menko_rh
```

### Accéder au shell PostgreSQL

```bash
docker compose exec postgres psql -U menko -d menko_rh
```

### Voir les logs structurés

```bash
# Tous les logs JSON
docker compose logs app | grep '"level":"ERROR"'

# Logs d'audit
docker compose exec postgres psql -U menko -d menko_rh -c \
  "SELECT actor_email, action, entity_type, timestamp FROM audit_logs ORDER BY timestamp DESC LIMIT 20;"
```

### Réinitialiser un compte verrouillé

```bash
docker compose exec postgres psql -U menko -d menko_rh -c \
  "UPDATE users SET failed_attempts = 0, locked_until = NULL WHERE email = 'user@example.com';"
```

---

## 6. Surveillance et alertes

### Endpoints Actuator disponibles

| Endpoint | Description |
|---|---|
| `/actuator/health` | Santé globale (DB, Redis) |
| `/actuator/metrics` | Métriques Micrometer |
| `/actuator/info` | Informations build |
| `/actuator/loggers` | Niveaux de logs (modifiable à chaud) |

> Les endpoints Actuator sensibles (metrics, loggers) doivent être protégés ou restreints en production (IP whitelist ou Basic Auth).

### Prometheus (optionnel)

L'application expose les métriques au format Prometheus sur `/actuator/prometheus`.  
Ajouter dans `prometheus.yml` :

```yaml
scrape_configs:
  - job_name: 'menko-rh'
    static_configs:
      - targets: ['menko-app:8080']
    metrics_path: '/actuator/prometheus'
```

---

## 7. Volumes Docker

| Volume | Contenu |
|---|---|
| `postgres_data` | Données PostgreSQL |
| `redis_data` | Données Redis (persistance) |
| `menko_storage` | Documents uploadés (contrats, diplômes…) |

**Important :** Ces volumes ne sont pas sauvegardés automatiquement. Mettre en place une stratégie de backup (voir section 5).

---

## 8. Dépannage

### L'application ne démarre pas

```bash
# Voir les logs complets
docker compose logs app

# Vérifier que PostgreSQL est prêt
docker compose exec postgres pg_isready -U menko -d menko_rh

# Vérifier les variables d'env
docker compose exec app env | grep -E "JWT|SPRING|APP_"
```

### Erreur Flyway au démarrage

```
FlywayException: Migration V3__xxx failed
```

→ La migration a échoué. Corriger le script SQL, puis :
```bash
# Si la migration a partiellement modifié la DB, il peut être nécessaire de la marquer comme réparée :
docker compose exec postgres psql -U menko -d menko_rh -c \
  "UPDATE flyway_schema_history SET success = true WHERE version = '3';"
```

### `JWT_SECRET` non défini

```
ERROR : JWT_SECRET must be set
```
→ La variable `JWT_SECRET` est manquante dans `.env`. Voir section 1.2.

### Connexion Redis échouée

```
NOAUTH Authentication required
```
→ `REDIS_PASSWORD` dans `.env` ne correspond pas à la valeur configurée dans Redis. Supprimer et recréer le volume Redis :
```bash
docker compose down
docker volume rm menko-rh_redis_data
docker compose up -d
```
