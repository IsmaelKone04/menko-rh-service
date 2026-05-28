# ADR-002 — JWT + Token Family pour la détection de vol

**Date :** 2026-05-26
**Statut :** Accepté
**Décideur :** Équipe Menko Digitech

---

## Contexte

Les plateformes RH sont des cibles privilégiées pour le vol de session (XSS, interception réseau). Il faut un mécanisme qui détecte automatiquement le vol de refresh token et révoque toutes les sessions compromises.

## Décision

### Structure des tokens

- **Access token** : JWT signé HMAC-SHA256, durée 15 minutes, claims = userId + roles + permissions + filialeId
- **Refresh token** : token opaque (48 bytes random URL-safe), durée 7 jours, stocké hashé (SHA-256) en base

### Token Family Pattern

Chaque refresh token appartient à une "famille" (`familyId` = UUID généré à la première connexion).

```
Login → familyId=F1, token=T1
Refresh T1 → révoque T1, émet T2 (même familyId=F1)
Refresh T2 → révoque T2, émet T3 (même familyId=F1)

Scénario de vol :
Attaquant utilise T2 (déjà révoqué) → détecté !
→ revokeAllByFamilyId(F1) → toutes les sessions révoquées
→ utilisateur doit se reconnecter
```

## Conséquences positives

- Détection automatique du vol de refresh token
- Révocation ciblée (une famille = une session initiale)
- Rotation systématique → fenêtre d'attaque réduite
- Hash SHA-256 en base → aucun token lisible en clair dans la DB

## Conséquences négatives

- Chaque refresh nécessite une écriture DB (révocation + création)
- Faux positifs possibles si le client envoie deux refreshes simultanément (race condition)
- Mitigation : index unique sur `token_hash` empêche les doublons

## Alternatives écartées

- **Session côté serveur** : contraire au principe stateless JWT, pas scalable horizontalement
- **Refresh token sans rotation** : vulnérable au vol silencieux indéfini
- **Blacklist JWT** : requiert une vérification DB à chaque requête (perd l'avantage du JWT)
