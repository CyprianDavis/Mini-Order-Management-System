# Mini Order Management System

Microservices learning project (Java 21, Spring Boot 4.0.9, Spring Cloud 2025.1.4). Design: `docs/sdd`.

## First-time setup (Milestone 1)
1. `cp .env.example .env` and set passwords.
2. Create the databases in your existing Postgres container:
   `./infrastructure/postgres/create-databases.sh <postgres-container-name>`
3. Start RabbitMQ: `docker compose -f infrastructure/docker-compose.yml --env-file .env up -d`
4. Build: `mvn clean verify`
5. Run one service (export the password env var first, e.g. `export CATALOG_DB_PASSWORD=...`):
   `mvn -pl product-catalog-service spring-boot:run`
   Flyway applies `V1__init.sql`; check `http://localhost:9081/actuator/health`.

## Layout
| Folder | Purpose |
|---|---|
| `common-web` | Error envelope only |
| `*-service` | Business services (ports 8081-8084, management 9081-9084) |
| `discovery-server`, `config-server`, `api-gateway` | Milestone 3; build with `mvn -Pinfra ...` |
| `config-repo` | Non-secret configuration served by Config Server |
| `infrastructure` | Compose files, RabbitMQ plugins, DB script, `build-images.sh` (Jib), observability config |

## Container images (Jib, no Dockerfiles)
- All images: `./infrastructure/build-images.sh` (adds `mom/<service>:<version>` and `:latest` to your local Docker). One service: `./infrastructure/build-images.sh order-service`. Include infra modules: `INFRA=1 ./infrastructure/build-images.sh`.
- Without a Docker daemon, or to push to a registry: `mvn -pl order-service jib:build -Dimage.registry=<registry>/<namespace>` (log in first). `jib:buildTar` writes a tarball.
- Base image `eclipse-temurin:21-jre`, runs as UID 10001, `MaxRAMPercentage=75`. Pin the exact base tag before sharing images.

## Notes
- Each service has its own database user; never share tables or DTOs between services.
- Versions in the parent POM were taken from the Spring Cloud 2025.1.4 release notes; confirm on start.spring.io.
- Starter names follow Spring Boot 4 conventions; if one fails to resolve, regenerate that module's dependencies on start.spring.io and keep the package layout.
