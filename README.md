# Mini Order Management System

A microservices-based learning project built with **Java 21, Spring Boot 4.0.9, and Spring Cloud 2025.1.4**. The system demonstrates distributed service communication, independent databases, inventory management, order processing, messaging, resilience, and observability.

The system design is documented in [`docs/sdd`](docs/sdd).

## Technology Stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Application Framework | Spring Boot 4.0.9 |
| Microservices Framework | Spring Cloud 2025.1.4 |
| Build Tool | Maven |
| Database | PostgreSQL |
| Database Migrations | Flyway |
| Messaging | RabbitMQ |
| Containerization | Docker |
| Container Image Build | Jib |
| Service Discovery | Eureka |
| Centralized Configuration | Spring Cloud Config |
| API Gateway | Spring Cloud Gateway |

## First-Time Setup

Follow these steps to prepare the development environment and run the first service.

### Prerequisites

Ensure the following are installed and available:

- Java 21
- Maven
- Docker and Docker Compose
- PostgreSQL (running in an existing Docker container)
- Git

### 1. Configure Environment Variables

Create your local environment file:

```bash
cp .env.example .env
```

Update `.env` with the required database and RabbitMQ credentials.

Do not commit `.env` or expose credentials in source control.

### 2. Create Service Databases

The project uses a separate database and database user for each business service.

Run:

```bash
./infrastructure/postgres/create-databases.sh <postgres-container-name>
```

Replace `<postgres-container-name>` with the name of your running PostgreSQL container.

### 3. Start RabbitMQ

Start the RabbitMQ infrastructure:

```bash
docker compose -f infrastructure/docker-compose.yml --env-file .env up -d
```

### 4. Build the Project

Run the Maven build:

```bash
mvn clean verify
```

### 5. Run the Product Catalog Service

Export the database password before starting the service:

```bash
export CATALOG_DB_PASSWORD=<your-database-password>
```

Start the service:

```bash
mvn -pl product-catalog-service spring-boot:run
```

Flyway automatically applies the initial database migration:

```text
V1__init.sql
```

Verify that the service is running:

```text
http://localhost:9081/actuator/health
```

A healthy response confirms that the application is running and its health endpoint is accessible.

## Project Structure

| Module / Directory | Responsibility |
|---|---|
| `common-web` | Shared web functionality, currently focused on the error response envelope. |
| `product-catalog-service` | Product catalog management. |
| `inventory-service` | Inventory and stock management. |
| `order-service` | Order processing and lifecycle management. |
| `notification-service` | Customer notification handling. |
| `discovery-server` | Service registration and discovery using Eureka. |
| `config-server` | Centralized application configuration. |
| `api-gateway` | Central entry point for routing requests to backend services. |
| `config-repo` | Non-sensitive configuration served by Config Server. |
| `infrastructure` | Docker Compose files, RabbitMQ plugins, PostgreSQL scripts, image build scripts, and observability configuration. |
| `docs/sdd` | System Design Document and architecture documentation. |

The business services use the following application and management ports:

| Service | Application Port | Management Port |
|---|---:|---:|
| Product Catalog | 8081 | 9081 |
| Inventory | 8082 | 9082 |
| Order | 8083 | 9083 |
| Notification | 8084 | 9084 |

Infrastructure modules are introduced in Milestone 3 and can be built using the `infra` Maven profile.

## Building Container Images

The project uses **Jib** to build container images without requiring Dockerfiles.

### Build All Business Service Images

```bash
./infrastructure/build-images.sh
```

The script builds images using the following naming convention:

```text
mom/<service>:<version>
mom/<service>:latest
```

### Build a Single Service Image

For example:

```bash
./infrastructure/build-images.sh order-service
```

### Include Infrastructure Modules

To include infrastructure modules in the image build:

```bash
INFRA=1 ./infrastructure/build-images.sh
```

### Build Without a Local Docker Daemon

To build and push an image directly to a container registry:

```bash
mvn -pl order-service jib:build \
  -Dimage.registry=<registry>/<namespace>
```

Authenticate with the target registry before running the command.

To build an image archive instead:

```bash
mvn -pl order-service jib:buildTar
```

## Container Image Configuration

The current Jib configuration uses:

| Setting | Value |
|---|---|
| Base Image | `eclipse-temurin:21-jre` |
| Runtime User | UID `10001` |
| JVM Memory Configuration | `MaxRAMPercentage=75` |
| Image Builder | Jib |
| Dockerfiles | Not required |

Pin the exact base image version or digest before distributing images to shared or production environments.

## Architecture and Development Guidelines

- Each business service owns its database and database schema.
- Services must not directly access another service's database tables.
- Do not share service-specific DTOs or persistence entities between business services.
- Use APIs or messaging contracts for inter-service communication.
- Keep secrets out of source control and centralized non-secret configuration.
- Use Flyway to manage database schema changes.
- Keep service-specific business logic within its owning service.
- Use the System Design Document in `docs/sdd` as the architectural reference.

## Development Milestones

The project is developed incrementally to make individual microservices concepts easier to implement and understand.

| Milestone | Focus |
|---|---|
| 1 | Core business services, database setup, initial migrations, health checks, and structured logging. |
| 2 | Product and inventory functionality, including business metrics. |
| 3 | API Gateway, service discovery, and centralized configuration. |
| 4 | Resilience and fault-tolerance mechanisms. |
| 5 | RabbitMQ messaging, reliable event publishing, and notifications. |
| 6 | Containerized deployment, observability, monitoring, and operational improvements. |

Refer to the SDD for the detailed implementation scope and acceptance criteria.

## Important Notes

1. Spring Cloud dependency versions are based on the Spring Cloud 2025.1.4 release line. Verify compatibility against the selected Spring Boot version before upgrading dependencies.
2. Spring Boot 4 uses updated starter conventions. If a dependency fails to resolve, verify its availability and compatibility before changing the module structure.
3. Keep credentials in environment variables or other secure configuration sources.
4. Run `mvn clean verify` after making changes to ensure the project builds and tests successfully.

---

**Project:** Mini Order Management System  
**Purpose:** Microservices architecture and distributed systems learning project  
**Design Documentation:** [`docs/sdd`](docs/sdd)