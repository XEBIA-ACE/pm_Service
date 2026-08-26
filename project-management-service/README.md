# Project Management Service

A production-ready **Spring Boot 3** microservice for managing projects, built with **Hexagonal Architecture** (Ports and Adapters), **PostgreSQL**, and **Spring Security** (JWT).

---

## Table of Contents

1. [Service Description](#service-description)
2. [Architecture Overview](#architecture-overview)
3. [Project Structure](#project-structure)
4. [Prerequisites](#prerequisites)
5. [Local Setup](#local-setup)
6. [Environment Variables](#environment-variables)
7. [API Endpoints](#api-endpoints)
8. [Running Tests](#running-tests)
9. [Docker Instructions](#docker-instructions)
10. [Database Migrations](#database-migrations)

---

## Service Description

The **Project Management Service** exposes a RESTful API that allows authenticated users to:

- **Create** new projects
- **Retrieve** a single project by ID
- **Update** a project's name, description, and status
- **Soft-delete** a project (sets status to `DELETED`)
- **List** all active/archived projects owned by a specific user

Projects have a lifecycle managed by the `ProjectStatus` enum: `ACTIVE → ARCHIVED → DELETED`.

---

## Architecture Overview

The service follows the **Hexagonal Architecture** (also known as *Ports and Adapters*) pattern, which cleanly separates business logic from infrastructure concerns.

```
┌─────────────────────────────────────────────────────────────────┐
│                        Driving Side (IN)                        │
│                                                                 │
│   HTTP Request ──► ProjectController ──► [Input Port]           │
│                    HealthController                             │
└────────────────────────────┬────────────────────────────────────┘
                             │  calls
┌────────────────────────────▼────────────────────────────────────┐
│                      Application Layer                          │
│                                                                 │
│   ProjectService implements:                                    │
│     CreateProjectUseCase   GetProjectUseCase                    │
│     UpdateProjectUseCase   DeleteProjectUseCase                 │
│     ListProjectsUseCase                                         │
│                                                                 │
│   Uses ──► [Output Port: ProjectRepository]                     │
└────────────────────────────┬────────────────────────────────────┘
                             │  implemented by
┌────────────────────────────▼────────────────────────────────────┐
│                       Driven Side (OUT)                         │
│                                                                 │
│   ProjectPersistenceAdapter ──► ProjectJpaRepository            │
│                                 (Spring Data JPA)               │
│                                 PostgreSQL                      │
└─────────────────────────────────────────────────────────────────┘
```

### Key Principles

| Layer | Package | Rule |
|---|---|---|
| **Domain** | `domain.model`, `domain.port` | Pure Java — zero framework imports |
| **Application** | `application.service` | Orchestrates use cases; depends only on ports |
| **Adapters (in)** | `adapter.in.web` | REST controllers; maps HTTP ↔ domain commands |
| **Adapters (out)** | `adapter.out.persistence` | JPA entities; maps domain ↔ database |
| **Config** | `config` | Spring wiring, Security, etc. |

---

## Project Structure

```
project-management-service/
├── src/
│   ├── main/
│   │   ├── java/com/projectmanagement/
│   │   │   ├── ProjectManagementApplication.java
│   │   │   ├── adapter/
│   │   │   │   ├── in/web/
│   │   │   │   │   ├── ProjectController.java
│   │   │   │   │   ├── HealthController.java
│   │   │   │   │   └── dto/
│   │   │   │   │       ├── CreateProjectRequest.java
│   │   │   │   │       ├── UpdateProjectRequest.java
│   │   │   │   │       └── ProjectResponse.java
│   │   │   │   └── out/persistence/
│   │   │   │       ├── ProjectJpaEntity.java
│   │   │   │       ├── ProjectJpaRepository.java
│   │   │   │       ├── ProjectPersistenceAdapter.java
│   │   │   │       └── ProjectMapper.java
│   │   │   ├── application/
│   │   │   │   ├── exception/ProjectNotFoundException.java
│   │   │   │   └── service/ProjectService.java
│   │   │   ├── config/
│   │   │   │   └── SecurityConfig.java
│   │   │   └── domain/
│   │   │       ├── model/
│   │   │       │   ├── Project.java
│   │   │       │   └── ProjectStatus.java
│   │   │       └── port/
│   │   │           ├── in/
│   │   │           │   ├── CreateProjectUseCase.java
│   │   │           │   ├── GetProjectUseCase.java
│   │   │           │   ├── UpdateProjectUseCase.java
│   │   │           │   ├── DeleteProjectUseCase.java
│   │   │           │   ├── ListProjectsUseCase.java
│   │   │           │   ├── CreateProjectCommand.java
│   │   │           │   └── UpdateProjectCommand.java
│   │   │           └── out/
│   │   │               └── ProjectRepository.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/
│   │           └── V1__create_projects_table.sql
│   └── test/
│       └── java/com/projectmanagement/
│           ├── adapter/in/web/HealthControllerTest.java
│           ├── adapter/out/persistence/ProjectPersistenceAdapterTest.java
│           └── application/service/ProjectServiceTest.java
├── Dockerfile
├── .dockerignore
├── .env.example
└── pom.xml
```

---

## Prerequisites

| Tool | Minimum Version |
|---|---|
| Java (JDK) | 21 |
| Maven | 3.9 |
| Docker | 24 |
| Docker Compose | 2.x |
| PostgreSQL | 15 (or use Docker) |

---

## Local Setup

### 1. Clone the repository

```bash
git clone <repository-url>
cd project-management-service
```

### 2. Configure environment variables

```bash
cp .env.example .env
# Edit .env and fill in your values
```

### 3. Start PostgreSQL with Docker

```bash
docker run -d \
  --name projectdb \
  -e POSTGRES_DB=projectdb \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=changeme \
  -p 5432:5432 \
  postgres:15-alpine
```

### 4. Build and run the application

```bash
# Export env vars (or use a tool like direnv)
export $(grep -v '^#' .env | xargs)

# Build
mvn clean package -DskipTests

# Run
java -jar target/project-management-service-*.jar
```

The service will be available at `http://localhost:8080`.

---

## Environment Variables

| Variable | Description | Default |
|---|---|---|
| `DB_HOST` | PostgreSQL hostname | `localhost` |
| `DB_PORT` | PostgreSQL port | `5432` |
| `DB_NAME` | Database name | `projectdb` |
| `DB_USERNAME` | Database username | `postgres` |
| `DB_PASSWORD` | Database password | *(required)* |
| `SERVER_PORT` | HTTP port the service listens on | `8080` |
| `JWT_SECRET` | Secret key for validating JWT tokens (≥ 256 bits) | *(required)* |

---

## API Endpoints

All `/api/v1/**` endpoints require a valid **Bearer JWT** token in the `Authorization` header.

### Health

| Method | Path | Auth | Description |
|---|---|---|---|
| `GET` | `/health` | None | Liveness probe — returns `{"status":"UP"}` |

### Projects

| Method | Path | Auth | Description |
|---|---|---|---|
| `POST` | `/api/v1/projects` | Bearer JWT | Create a new project |
| `GET` | `/api/v1/projects/{id}` | Bearer JWT | Get a project by ID |
| `PUT` | `/api/v1/projects/{id}` | Bearer JWT | Update a project |
| `DELETE` | `/api/v1/projects/{id}` | Bearer JWT | Soft-delete a project |
| `GET` | `/api/v1/projects?ownerId={uuid}` | Bearer JWT | List projects by owner |

### Request / Response Examples

#### Create Project

```http
POST /api/v1/projects
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "My New Project",
  "description": "A description of the project",
  "ownerId": "22222222-2222-2222-2222-222222222222"
}
```

```json
HTTP/1.1 201 Created
{
  "id": "11111111-1111-1111-1111-111111111111",
  "name": "My New Project",
  "description": "A description of the project",
  "ownerId": "22222222-2222-2222-2222-222222222222",
  "status": "ACTIVE",
  "createdAt": "2024-06-01T12:00:00Z",
  "updatedAt": "2024-06-01T12:00:00Z"
}
```

#### Update Project

```http
PUT /api/v1/projects/11111111-1111-1111-1111-111111111111
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Renamed Project",
  "description": "Updated description",
  "status": "ARCHIVED"
}
```

#### Error Responses

| HTTP Status | Scenario |
|---|---|
| `400 Bad Request` | Validation failure (missing/invalid fields) |
| `401 Unauthorized` | Missing or invalid JWT token |
| `404 Not Found` | Project with the given ID does not exist |
| `500 Internal Server Error` | Unexpected server error |

---

## Running Tests

### Unit tests only (no database required)

```bash
mvn test
```

### All tests including integration tests

```bash
mvn verify
```

### Test coverage report

```bash
mvn verify
# Report generated at: target/site/jacoco/index.html
```

---

## Docker Instructions

### Build the image

```bash
docker build -t project-management-service:latest .
```

### Run the container

```bash
docker run -d \
  --name project-management-service \
  -p 8080:8080 \
  -e DB_HOST=host.docker.internal \
  -e DB_PORT=5432 \
  -e DB_NAME=projectdb \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=changeme \
  -e JWT_SECRET=your-256-bit-secret-here \
  project-management-service:latest
```

### Using Docker Compose (recommended)

Create a `docker-compose.yml` in the project root:

```yaml
version: "3.9"
services:
  db:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: projectdb
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: changeme
    ports:
      - "5432:5432"
    volumes:
      - pgdata:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres"]
      interval: 10s
      timeout: 5s
      retries: 5

  app:
    image: project-management-service:latest
    build: .
    ports:
      - "8080:8080"
    environment:
      DB_HOST: db
      DB_PORT: 5432
      DB_NAME: projectdb
      DB_USERNAME: postgres
      DB_PASSWORD: changeme
      JWT_SECRET: change-me-in-production
    depends_on:
      db:
        condition: service_healthy

volumes:
  pgdata:
```

```bash
docker compose up --build
```

---

## Database Migrations

Schema migrations are managed by **Flyway** and run automatically on application startup.

| Migration | File | Description |
|---|---|---|
| V1 | `V1__create_projects_table.sql` | Creates the `projects` table with indexes |

To add a new migration, create a file following the naming convention:

```
src/main/resources/db/migration/V{version}__{description}.sql
```

---

## License

This project is provided as a scaffold template. Replace this section with your actual license.
