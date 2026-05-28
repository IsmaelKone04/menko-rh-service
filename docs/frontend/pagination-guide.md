# Guide de pagination — Menko RH API

> Phase 1 — Version 0.1.0

---

## Format standard

Tous les endpoints de liste retournent une réponse paginée :

```json
{
  "success": true,
  "data": {
    "content": [ /* éléments de la page */ ],
    "page": 0,
    "size": 20,
    "totalElements": 150,
    "totalPages": 8,
    "first": true,
    "last": false,
    "sort": "createdAt,desc"
  }
}
```

---

## Paramètres de requête

| Paramètre | Type | Défaut | Max | Description |
|---|---|---|---|---|
| `page` | integer | `0` | — | Page demandée (base 0) |
| `size` | integer | `20` | `100` | Éléments par page |
| `sort` | string | `createdAt,desc` | — | `champ,direction` |

### Directions de tri

- `asc` — croissant
- `desc` — décroissant

### Exemple complet

```
GET /api/v1/admin/users?page=2&size=10&sort=lastName,asc&search=dupont
```

---

## Champs de tri disponibles par ressource

### Utilisateurs (`/admin/users`)
- `lastName`, `firstName`, `email`, `createdAt`, `lastLoginAt`

### Historique connexions (`/sessions/login-history`)
- `createdAt`

### Logs d'audit (`/audit/logs`)
- `createdAt`, `entityType`, `action`

---

## Implémentation recommandée (pseudo-code)

```typescript
interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
  sort: string;
}

async function fetchPage<T>(
  url: string,
  page: number,
  size: number = 20,
  sort: string = 'createdAt,desc',
  filters: Record<string, string> = {}
): Promise<PageResponse<T>> {
  const params = new URLSearchParams({
    page: String(page),
    size: String(size),
    sort,
    ...filters
  });
  const response = await apiClient.get(`${url}?${params}`);
  return response.data.data;
}

// Usage
const usersPage = await fetchPage<UserResponse>(
  '/api/v1/admin/users',
  0,
  20,
  'lastName,asc',
  { search: 'dupont', filialeId: 'uuid' }
);
```

---

## Gestion des cas limites

- `page` >= `totalPages` → retourne une page vide (`content: []`)
- `size` > 100 → l'API retourne 400 `VALIDATION_ERROR`
- `sort` sur un champ inexistant → l'API ignore et utilise le défaut
