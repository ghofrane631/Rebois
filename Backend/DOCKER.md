# Docker – Forest Fire Watch

Basé sur l'atelier « Docker Compose » du cours (Dockerfile multi-stage Maven puis JRE, `.dockerignore`, réseau Compose, `depends_on` + `healthcheck`, fichier `.env`).

```bash
cd Backend
cp .env.example .env            # optionnel : changer les mots de passe par défaut
docker compose config --quiet && echo OK
docker compose up -d --build    # 1re fois : 10 à 20 min (téléchargement Maven)
docker compose ps               # tous les services doivent être « healthy »
docker compose down             # arrêter (données conservées) | down -v : tout effacer
```

| Conteneur | Port poste | Rôle |
|---|---|---|
| api-gateway | 8080 | point d'entrée unique (JWT vérifié ici) |
| eureka | 8761 | découverte de services |
| config-server | 8888 | configuration centralisée (`config-server/src/main/resources/config/`) |
| keycloak | 8180 | realm `forest-fire-watch` importé au démarrage |
| user-service / foret-service / ms-signalement / ms-risque / ressources-service / coordination-crise / restauration-service | 8081 à 8087 | microservices |
| mysql (3307), postgres+PostGIS (5433), mongo (27017), rabbitmq (5672, console 15672) | | une base par service |

Ordre de démarrage : bases, RabbitMQ, Keycloak, Config Server et Eureka deviennent « healthy », puis les microservices, puis le Gateway.
Bases : MySQL pour Risque, Coordination, Ressources, Restauration (créées par les services) ; PostgreSQL/PostGIS pour User et Forêt (script `docker/init-postgres.sql`) ; MongoDB pour Signalement.

Statut de vérification : fichiers écrits et YAML validé, mais `docker compose up` n'a pas été exécuté (Docker non installé sur le poste de développement). À lancer et contrôler dans Eureka (http://localhost:8761).
