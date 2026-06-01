# Guide d'authentification — Menko RH API

> Version 0.10.0 — Tous modules (Phases 1–9)

---

## Flux complet d'authentification

```
┌─────────┐                         ┌──────────┐                    ┌──────┐
│ Frontend│                         │  API     │                    │  DB  │
└────┬────┘                         └────┬─────┘                    └──┬───┘
     │                                   │                             │
     │  POST /auth/login                 │                             │
     │  { email, password }              │                             │
     │──────────────────────────────────>│                             │
     │                                   │  vérif. email + bcrypt      │
     │                                   │────────────────────────────>│
     │                                   │<────────────────────────────│
     │  200 { accessToken, refreshToken }│                             │
     │<──────────────────────────────────│                             │
     │                                   │                             │
     │  GET /auth/me                     │                             │
     │  Authorization: Bearer <access>   │                             │
     │──────────────────────────────────>│                             │
     │  200 { user }                     │                             │
     │<──────────────────────────────────│                             │
     │                                   │                             │
     │  ... 15 minutes ...               │                             │
     │                                   │                             │
     │  GET /some-endpoint               │                             │
     │  Authorization: Bearer <access>   │                             │
     │──────────────────────────────────>│                             │
     │  401 TOKEN_EXPIRED                │                             │
     │<──────────────────────────────────│                             │
     │                                   │                             │
     │  POST /auth/refresh               │                             │
     │  { refreshToken }                 │                             │
     │──────────────────────────────────>│                             │
     │  200 { nouveau accessToken,       │                             │
     │         nouveau refreshToken }    │                             │
     │<──────────────────────────────────│                             │
     │                                   │                             │
     │  Retry GET /some-endpoint         │                             │
     │  Authorization: Bearer <nouveau>  │                             │
     │──────────────────────────────────>│                             │
```

---

## Stockage des tokens (recommandations)

| Token | Stockage recommandé | Raison |
|---|---|---|
| `accessToken` | Variable JS en mémoire | Disparaît à la fermeture de l'onglet, pas accessible via XSS |
| `refreshToken` | `HttpOnly` Cookie | Non accessible via JS, protégé contre XSS |

> **Si HttpOnly Cookie impossible** (SPA mobile, React Native) : utiliser SecureStorage (Keychain iOS, Keystore Android).

---

## Implémentation — Intercepteur HTTP (pseudo-code)

```typescript
// Exemple avec axios
const apiClient = axios.create({ baseURL: 'http://localhost:8080' });

// Injecter l'accessToken dans chaque requête
apiClient.interceptors.request.use(config => {
  const token = memoryStore.getAccessToken();
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// Gérer l'expiration + refresh automatique
apiClient.interceptors.response.use(
  response => response,
  async error => {
    const original = error.config;
    if (error.response?.status === 401 && !original._retry) {
      original._retry = true;
      try {
        const { data } = await axios.post('/api/v1/auth/refresh', {
          refreshToken: cookieStore.getRefreshToken()
        });
        memoryStore.setAccessToken(data.data.accessToken);
        cookieStore.setRefreshToken(data.data.refreshToken);
        original.headers.Authorization = `Bearer ${data.data.accessToken}`;
        return apiClient(original);
      } catch (refreshError) {
        // Refresh échoué → rediriger vers login
        memoryStore.clearAccessToken();
        cookieStore.clearRefreshToken();
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);
```

---

## Gestion du verrouillage de compte

Après **5 tentatives échouées**, le compte est verrouillé pendant **30 minutes**.

La réponse sera :
```json
{
  "success": false,
  "error": {
    "code": "ACCOUNT_LOCKED",
    "message": "Compte verrouillé. Réessayez dans 28 minutes ou contactez l'administrateur."
  }
}
```

L'interface doit :
1. Afficher le message d'erreur
2. Désactiver le bouton de connexion temporairement
3. Proposer le lien "Mot de passe oublié"

---

## Détection de vol de session (TokenFamilyCompromised)

Si l'API retourne `TOKEN_FAMILY_COMPROMISED` :
- Toutes les sessions de l'utilisateur ont été révoquées
- L'utilisateur doit se reconnecter
- Afficher un avertissement sécurité : _"Activité suspecte détectée sur votre compte. Veuillez vous reconnecter."_

---

## Réinitialisation de mot de passe

```
1. Utilisateur clique "Mot de passe oublié"
2. Frontend affiche formulaire email
3. POST /api/v1/auth/forgot-password { email }
   → Toujours 200 (anti-énumération)
4. Afficher : "Si cet email est enregistré, un lien a été envoyé."
5. Utilisateur reçoit email avec lien : https://app.menko-rh.com/reset-password?token=abc123
6. Frontend extrait le token de l'URL
7. Afficher formulaire nouveau mot de passe
8. POST /api/v1/auth/reset-password { token, newPassword, confirmPassword }
9. Si 200 → rediriger vers login avec message succès
10. Si 400/401 → afficher erreur (token invalide ou expiré)
```

---

## Claims du JWT (informations dans le token)

Le frontend peut décoder le JWT (partie base64) pour obtenir :

```json
{
  "sub": "550e8400-e29b-41d4-a716-446655440000",
  "email": "admin@menko-rh.com",
  "roles": ["SUPER_ADMIN"],
  "permissions": ["EMPLOYEE_READ", "EMPLOYEE_WRITE"],
  "filialeId": null,
  "iat": 1705312200,
  "exp": 1705313100
}
```

> Ces données permettent de gérer l'affichage conditionnel côté frontend **sans appel API supplémentaire**.

---

## Multi-session

Un utilisateur peut avoir plusieurs sessions actives (différents appareils).

- `GET /api/v1/sessions` : liste les sessions actives
- `DELETE /api/v1/sessions/{id}` : révoque une session spécifique
- `POST /api/v1/auth/logout-all` : révoque toutes les sessions

Recommandation UX : afficher une page "Appareils connectés" dans les paramètres du compte.
