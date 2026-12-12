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
