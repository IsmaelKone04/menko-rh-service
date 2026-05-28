# Codes d'erreur — Menko RH API

> Phase 1 — Version 0.1.0

Tous les codes d'erreur suivent le format :

```json
{
  "success": false,
  "error": {
    "code": "ERROR_CODE",
    "message": "Message lisible par l'humain",
    "details": [],
    "timestamp": "...",
    "path": "/api/v1/...",
    "requestId": "uuid"
  }
}
```

---

## Erreurs d'authentification (401)

| Code | Message type | Quand |
|---|---|---|
| `AUTHENTICATION_FAILED` | "Email ou mot de passe incorrect" | Credentials invalides au login |
| `UNAUTHORIZED` | "Authentification requise" | Token absent ou malformé |
| `TOKEN_EXPIRED` | "Session expirée, veuillez vous reconnecter" | accessToken ou refreshToken expiré |
| `TOKEN_REVOKED` | "Session révoquée" | Token déjà révoqué (logout effectué) |
| `TOKEN_FAMILY_COMPROMISED` | "Activité suspecte détectée — veuillez vous reconnecter" | Refresh token volé détecté |

**Action recommandée :** Rediriger vers la page de login.

---

## Erreurs d'autorisation (403)

| Code | Message type | Quand |
|---|---|---|
| `ACCOUNT_LOCKED` | "Compte temporairement verrouillé" | 5 tentatives échouées → lock 30min |
| `ACCOUNT_INACTIVE` | "Compte désactivé" | Admin a désactivé le compte |
| `PERMISSION_DENIED` | "Vous n'avez pas les droits nécessaires" | Rôle insuffisant |

**Action recommandée :** Pour `ACCOUNT_LOCKED`, afficher un timer et le lien "Mot de passe oublié". Pour `PERMISSION_DENIED`, masquer les fonctionnalités non accessibles.

---

## Erreurs de validation (400)

| Code | Message type | Quand |
|---|---|---|
| `VALIDATION_ERROR` | "Erreur de validation" | Champ manquant ou invalide |
| `INVALID_PASSWORD_RESET_TOKEN` | "Lien de réinitialisation invalide ou expiré" | Token reset invalide/expiré/déjà utilisé |

La propriété `details` contient les erreurs champ par champ :
```json
"details": [
  { "field": "email", "message": "Format email invalide" },
  { "field": "password", "message": "Le mot de passe est obligatoire" }
]
```

---

## Erreurs de ressource (404)

| Code | Message type | Quand |
|---|---|---|
| `USER_NOT_FOUND` | "Utilisateur introuvable" | ID utilisateur inexistant |
| `FILIALE_NOT_FOUND` | "Filiale introuvable" | ID filiale inexistant |

---

## Erreurs de conflit (409)

| Code | Message type | Quand |
|---|---|---|
| `USER_ALREADY_EXISTS` | "Un compte avec cet email existe déjà" | Création d'un user avec email existant |

---

## Rate Limiting (429)

| Code | Message type | Quand |
|---|---|---|
| `RATE_LIMIT_EXCEEDED` | "Trop de requêtes. Réessayez dans quelques secondes." | >20 req/min sur /auth/login |

Le header `Retry-After` est inclus dans la réponse.

---

## Erreur serveur (500)

| Code | Message type | Quand |
|---|---|---|
| `INTERNAL_ERROR` | "Une erreur interne est survenue. Veuillez réessayer." | Exception non gérée |

**Action recommandée :** Afficher un message générique et inclure le `requestId` pour faciliter le support.

---

## Gestion recommandée côté frontend

```typescript
function handleApiError(error: ApiError): string {
  switch (error.code) {
    case 'AUTHENTICATION_FAILED':
      return 'Email ou mot de passe incorrect.';
    case 'ACCOUNT_LOCKED':
      return 'Votre compte est temporairement verrouillé. Réessayez dans 30 minutes.';
    case 'TOKEN_FAMILY_COMPROMISED':
      return 'Activité suspecte détectée. Veuillez vous reconnecter.';
    case 'VALIDATION_ERROR':
      return error.details.map(d => `${d.field}: ${d.message}`).join(', ');
    case 'RATE_LIMIT_EXCEEDED':
      return 'Trop de tentatives. Réessayez dans quelques secondes.';
    default:
      return `Erreur inattendue (${error.requestId}). Contactez le support.`;
  }
}
```
