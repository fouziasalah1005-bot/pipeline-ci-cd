# pipeline-ci-cd

Monorepo regroupant trois applications indépendantes :

| Dossier            | Technologie             | Port | API / Base                          |
|--------------------|-------------------------|------|-------------------------------------|
| `frontend/`        | Angular 22              | 4200 | consomme les deux API               |
| `product-service/` | Spring Boot 4 / Java 21 | 8081 | `/api/products` · PostgreSQL `productdb` (5432) |
| `order-service/`   | Spring Boot 4 / Java 21 | 8082 | `/api/orders` · PostgreSQL `orderdb` (5433)     |

Le `order-service` appelle lui-même le `product-service` (prix et stock) lors de la création d'une commande.
Chaque microservice possède sa propre base de données (*database-per-service*).

## Prérequis

- Java 21 (Maven n'est pas nécessaire : chaque backend embarque le Maven Wrapper `mvnw`)
- Node.js 22+ et npm
- Docker Desktop (pour PostgreSQL)

## Lancer en local

```bash
# 1. Bases de données PostgreSQL (une fois, elles restent démarrées)
docker compose up -d
docker compose ps             # attendre "healthy"

# 2. product-service (http://localhost:8081)
cd product-service
./mvnw spring-boot:run        # Windows : .\mvnw.cmd spring-boot:run

# 3. order-service (http://localhost:8082)
cd order-service
./mvnw spring-boot:run

# 4. frontend (http://localhost:4200)
cd frontend
npm install
npm start
```

Au premier démarrage, Flyway crée les tables et insère les produits de démo
(`src/main/resources/db/migration`). Les données sont conservées entre les redémarrages.

```bash
docker compose down       # arrête les bases (données conservées)
docker compose down -v    # arrête et SUPPRIME les données
```

## Configuration

Valeurs par défaut adaptées au `docker-compose.yml`, surchargeables par variables d'environnement :

| Variable              | product-service                              | order-service                              |
|-----------------------|----------------------------------------------|--------------------------------------------|
| `DB_URL`              | `jdbc:postgresql://localhost:5432/productdb` | `jdbc:postgresql://localhost:5433/orderdb` |
| `DB_USERNAME` / `DB_PASSWORD` | `product` / `product`                | `order` / `order`                          |
| `PRODUCT_SERVICE_URL` | —                                            | `http://localhost:8081`                    |

Les identifiants par défaut sont réservés au développement local (voir `.env.example`).

## Tests

```bash
cd product-service && ./mvnw test
cd order-service   && ./mvnw test
cd frontend        && npm test -- --watch=false
```

Les tests d'intégration (`*ApplicationTests`, `*RepositoryTest`) démarrent un PostgreSQL éphémère
via **Testcontainers** : Docker doit être lancé. Sans Docker, ils sont ignorés et les tests unitaires s'exécutent.

## Architecture des microservices

Chaque backend suit la même architecture en couches :

```
com.pipeline.<service>/
├── controller/   couche HTTP (REST, validation, codes de statut)
├── service/      interfaces métier
│   └── impl/     implémentations (règles, transactions, logs)
├── repository/   accès aux données (Spring Data JPA)
├── entity/       entités JPA
├── dto/          contrats JSON (records)
├── mapper/       conversions entity <-> DTO
├── client/       appels vers d'autres microservices (order-service)
├── exception/    exceptions métier + gestion globale (RFC 9457)
└── config/       CORS, propriétés typées, clients HTTP, OpenAPI
src/main/resources/
├── application.yml
└── db/migration/ scripts Flyway V1__..., V2__...
```

## URLs utiles

- Swagger UI : http://localhost:8081/swagger-ui.html, http://localhost:8082/swagger-ui.html
- Santé : http://localhost:8081/actuator/health, http://localhost:8082/actuator/health
- PostgreSQL : `docker exec -it product-db psql -U product -d productdb` / `docker exec -it order-db psql -U order -d orderdb`
