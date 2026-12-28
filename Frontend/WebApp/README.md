# WebApp : frontend de Forest Fire Watch (Angular 18)

L'application consomme les API des 7 microservices **uniquement à travers la Gateway**.
La connexion se fait sur la page de **Keycloak** : l'application ne voit jamais le mot de passe.

```
Navigateur ──► WebApp (4200) ──/api──► API Gateway (8080) ──► microservices
     └────────► Keycloak (8180) : connexion, jeton JWT
```

## Lancer

Avec Docker, le frontend démarre avec le reste du projet (dossier `Backend`) :

```bash
docker compose up -d --build      # puis http://localhost:4200
```

Pour développer (Node 20 ou plus, backend déjà lancé) :

```bash
npm install
npm start                         # http://localhost:4200
```

Comptes de démonstration (mot de passe = nom) : `admin`, `garde`, `protection`, `benevole`.

## Écrans

| Page | Microservice | Ce qu'on y fait |
|---|---|---|
| Signalements | Signalement | signaler un feu (garde, bénévole), le confirmer (garde) |
| Incidents | Coordination | suivre l'incident, le maîtriser, le clore (protection civile, admin) |
| Ressources | Ressources | ajouter un véhicule (admin), réserver et libérer (protection civile, admin) |
| Forêt | Forêt | voir les secteurs et les feux en cours |
| Risque | Risque | voir l'indice de danger, ajouter un relevé météo (garde) |
| Restauration | Restauration | évaluer, planifier, suivre la repousse (garde, admin) |
| Utilisateurs | User | mon profil, les profils, ajouter une caserne (admin) |

## Organisation du code (`src/app`)

| Dossier | Rôle |
|---|---|
| `auth/` | `AuthService` (connexion Keycloak) et `JetonInterceptor` (ajoute le jeton à chaque demande) |
| `services/` | un service Angular par microservice : les appels HTTP |
| `models/` | les données échangées, mêmes champs que dans Swagger |
| un dossier par page | le composant : `.ts` (logique) et `.html` (affichage) |
| `partage/` | messages d'erreur, libellés et dates lisibles |

Les boutons s'affichent selon le rôle, mais la vraie sécurité reste dans le backend (401, 403).
