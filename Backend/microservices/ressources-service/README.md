# ressources-service : Service 5 de Forest Fire Watch

Recense les moyens de lutte (camions-citernes, équipes au sol, hélicoptères, bulldozers) de chaque caserne
et gère leur **disponibilité**, leur **réservation** et leur **libération**.

| | |
|---|---|
| Technologie | Spring Boot 3.3 · Java 17 · Maven |
| Base | MySQL : `ressources_db` (propre au service, aucune table partagée) |
| Port | 8085 (2e instance : 8095) |
| Eureka | `ressources-service` |
| Accès par la Gateway | http://localhost:8080/api/ressources |
| Swagger | http://localhost:8085/swagger-ui.html |

## Règles métier

1. **Les plus proches d'abord** : les moyens sont triés par distance GPS au feu (formule de Haversine).
2. **Réserve minimale** : une caserne garde toujours au moins 1 camion-citerne disponible (`ressources.reserve-minimale-camions`).
3. **Tout ou rien** : si on ne trouve pas assez de moyens, rien n'est réservé et la réponse est 409.
4. Un moyen `RESERVEE` ne peut pas partir en maintenance (409).

## Contrat d'API

| Méthode | Route | Description | Codes |
|---|---|---|---|
| POST | `/api/ressources` | Recenser un moyen | 201, 400 |
| GET | `/api/ressources?gouvernorat=&statut=` | Moyens par zone et statut | 200 |
| GET | `/api/ressources/{id}` | Détail d'un moyen | 200, 404 |
| GET | `/api/ressources/instance` | Instance qui a répondu (démo load balancing) | 200 |
| PATCH | `/api/ressources/{id}/statut` | Maintenance ou retour | 200, 404, 409 |
| POST | `/api/ressources/reservations` | Réserver les plus proches (appelé par Coordination de crise) | 201, 400, 409 |
| GET | `/api/ressources/reservations?incidentId=` | Moyens d'un incident | 200 |
| DELETE | `/api/ressources/reservations/{id}` | Libérer une réservation | 204, 404 |

```http
POST /api/ressources/reservations
{"incidentId":5, "type":"CAMION_CITERNE", "nombre":2, "lat":36.42, "lng":10.08}
→ 201 {"incidentId":5, "ressources":[1, 2], "reservations":[...]}
→ 409 {"error":"AUCUN_MOYEN_DISPONIBLE", "message":"Demandés : 2 CAMION_CITERNE, disponibles : 1"}
```

## Architecture : Eureka + API Gateway

```
Client (Postman / Angular)
        │  http://localhost:8080/api/ressources/...
        ▼
   API Gateway (8080) ──── demande l'adresse de "ressources-service" ───► Eureka (8761)
        │                                                                   ▲
        │  lb://ressources-service (répartition entre les instances)        │ enregistrement
        ▼                                                                   │ + heartbeat
   ressources-service (8085)   ressources-service (8095) ───────────────────┘
        │
        ▼
   MySQL ressources_db
```

- **Eureka (discovery-server)** : chaque instance s'enregistre au démarrage, envoie un heartbeat,
  et publie son état `/actuator/health` (`eureka.client.healthcheck.enabled`). Si MySQL tombe, l'instance passe DOWN.
- **API Gateway** : point d'entrée unique. La route `Path=/api/ressources/**` → `lb://ressources-service`
  fait chercher les instances dans Eureka (découverte côté client) et répartit les requêtes entre elles.
- Le service est appelé par Coordination de crise pour réserver des moyens ; il n'appelle aucun autre service.

## Lancer le projet dans IntelliJ

**Ordre de démarrage :**
1. MySQL (XAMPP : `root` sans mot de passe). La base `ressources_db` est créée automatiquement.
2. `discovery-server` (Eureka, port 8761).
3. `ressources-service` : lancer `RessourcesServiceApplication`. 10 moyens de démonstration sont insérés au premier démarrage.
4. `api-gateway` (port 8080).

Ou en une fois : `powershell -ExecutionPolicy Bypass -File Backend\demarrer.ps1`.

**Vérifier :**
- http://localhost:8761 montre `RESSOURCES-SERVICE` et `API-GATEWAY` en UP ;
- http://localhost:8080/actuator/gateway/routes liste les routes ;
- http://localhost:8080/api/ressources renvoie les 10 moyens (passe par la Gateway) ;
- http://localhost:8085/actuator/health affiche `UP` avec le détail `db` et `discoveryComposite`.

**Démo du load balancing :** lancer une 2e instance avec la variable d'environnement `SERVER_PORT=8095`
(IntelliJ : *Edit Configurations* → *Environment variables*), ou `demarrer.ps1 -DeuxInstances`.
Eureka affiche alors 2 instances, et `GET http://localhost:8080/api/ressources/instance` répond
tour à tour `ressources-service:8085` et `ressources-service:8095`.

**Tests** : `mvn test`, ou un clic droit sur `src/test/java` puis **Run 'All Tests'**. Ils utilisent MySQL
(XAMPP lancé) sur une base séparée `ressources_test_db`, créée et vidée automatiquement : `ressources_db` n'est jamais touchée.

## Démo pour la validation (avec les données de démo)

1. `POST /api/ressources/reservations` avec `{"incidentId":5,"type":"CAMION_CITERNE","nombre":2,"lat":36.42,"lng":10.08}`
   → **201** : 2 camions de Zaghouan, la caserne la plus proche.
2. Le même appel avec `"incidentId":6` → **409** `AUCUN_MOYEN_DISPONIBLE`. Il reste 1 camion réservable à Jendouba,
   car Zaghouan et Siliana gardent leur dernier camion.
3. `GET /api/ressources/reservations?incidentId=5` → les 2 réservations `ACTIVE`.
4. `DELETE /api/ressources/reservations/{id}` → **204**, et le camion redevient `DISPONIBLE`.
