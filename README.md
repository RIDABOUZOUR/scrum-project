# Scrum Project Management System

A production-ready full-stack application built with Angular 20, Spring Boot, Spring Security, JWT, PostgreSQL, and Docker.

## Project Overview

### Purpose

This project is a comprehensive Scrum project management tool that allows users to manage projects, product backlogs, sprints, user stories, and tasks.

### Main Features

- **Project Management**: Create and track multiple software projects.
- **Backlogs & Sprints**: Manage Product Backlogs and plan Sprints.
- **Tasks & User Stories**: Create User Stories, break them down into Tasks, and track their progress (TODO, IN_PROGRESS, DONE).
- **Authentication**: Secure JWT-based authentication and role-based access control.
- **Monitoring**: Spring Boot Actuator and Micrometer metrics, ready for Prometheus and Grafana (optional services in `docker-compose.yml`).

### Technologies Used

- **Frontend**: Angular 20, TypeScript, RxJS, Reactive Forms.
- **Backend**: Java 21, Spring Boot 3.5, Spring Security, Spring Data JPA, Flyway, MapStruct.
- **Database**: PostgreSQL 15.
- **Infrastructure**: Docker, Docker Compose, Nginx.
- **Observability**: Prometheus, Grafana, Spring Boot Actuator.

---

## Architecture

The application uses a modern multi-tier architecture containerized with Docker.

```mermaid
graph LR
  Client[Browser/Client] --> Nginx

  subgraph Docker Compose
    Nginx --> Angular[Angular 20 Static Assets]
    Nginx --> Spring[Spring Boot API]
    Spring --> DB[(PostgreSQL)]

    Prometheus --> Spring
    Grafana --> Prometheus
  end
```

### Request Flow

`Angular` → `HTTP Interceptor (Attaches JWT)` → `Nginx` → `Spring Security Filter` → `Controller` → `PostgreSQL`

---

## Requirements

To run this project locally, you need the following installed:

- **Docker** and **Docker Compose**
- _(Optional for local dev without Docker)_: Java 21, Node.js 22+ (no Maven install needed: use the `./mvnw` wrapper)

---

## Installation

### 1. Environment Variables

1. Copy `.env.example` to `.env`:
   ```bash
   cp .env.example .env
   ```
2. Fill in `.env`. There are **no default secrets**: the backend and `docker compose` refuse to start without them.
   - `DB_PASSWORD` (required): e.g. `openssl rand -base64 24`
   - `JWT_SECRET` (required): at least 32 bytes, e.g. `openssl rand -base64 48`. Placeholder values that were ever published in this repository are rejected.
   - `DB_USERNAME`: database user (default `scrum_user`)
   - `JWT_EXPIRATION`: access-token lifetime in ms (default `900000`, 15 min). Keep it short: sessions are renewed through the refresh cookie.
   - `CORS_ALLOWED_ORIGINS`: allowed origins (e.g. `http://localhost`)
   - `ADMIN_USERNAME` / `ADMIN_PASSWORD` / `ADMIN_EMAIL`: optional first administrator
   - `GRAFANA_ADMIN_PASSWORD`: only if you enable Grafana in `docker-compose.yml`

_Never commit real credentials: `.env` is ignored by git. The `gitleaks` CI job scans every pushed commit._

### 2. Production Deployment (Docker)

The complete stack is defined in `docker-compose.yml` and can be built and run with a single command.

Build and start the application:

```bash
docker compose up --build -d
```

This will start:

1. **PostgreSQL**: internal only, no published port
2. **Spring Boot Backend**: internal only, reached through Nginx (`SPRING_PROFILES_ACTIVE=prod` by default, so Swagger is off)
3. **Nginx & Angular Frontend** on port `80`, the only entry point

Prometheus and Grafana are commented out in `docker-compose.yml`.

To reach the database (`127.0.0.1:5432`) and the API (`127.0.0.1:8080`, with Swagger) directly from your machine, add the dev overlay:

```bash
docker compose -f docker-compose.yml -f docker-compose.dev.yml up --build -d
```

Stop the stack:

```bash
docker compose down
```

View logs:

```bash
docker compose logs -f
```

---

## Development Instructions

If you prefer to run the applications outside of Docker for development purposes:

### Running the Backend

1. **Start a local PostgreSQL database** or use the Docker one (the dev overlay publishes it on `127.0.0.1:5432`):
   ```bash
   docker compose -f docker-compose.yml -f docker-compose.dev.yml up -d database
   ```
2. **Run Spring Boot**:

   ```bash
   ./mvnw spring-boot:run
   ```

   _(Ensure environment variables from `.env` are exported in your terminal session)_

### Running the Angular Frontend

1. **Install dependencies**:
   ```bash
   cd frontend
   npm install
   ```
2. **Start the development server**:

   ```bash
   npm start
   ```

   The application will be available at `http://localhost:4200`.

### Testing

#### Unit and Integration Tests (Backend)

The backend test suite uses JUnit 5, Mockito and **Testcontainers**: integration tests (`@IntegrationTest`) run against a real PostgreSQL 15, migrated by Flyway and validated by Hibernate, exactly like production. **Docker must be running.** All integration test classes share one Spring context and one container.

**Run tests:**

```bash
./mvnw test
```

**Generate Coverage Report (JaCoCo):**

```bash
./mvnw clean test jacoco:report
```

_Coverage requirement: at least 85 % of lines and 60 % of branches (JaCoCo check in `pom.xml`, run by `./mvnw verify`). The report is generated at `target/site/jacoco/index.html`._

`FlywayMigrationTest` also replays the migrations on databases in their legacy states (created by the old `ddl-auto=update`, numeric enums, two active sprints in a project).

#### Frontend Tests

Needs Google Chrome or Chromium (set `CHROME_BIN` if it is not on the `PATH`):

```bash
cd frontend
npx ng test --watch=false --browsers=ChromeHeadless
```

#### Continuous Integration

`.github/workflows/ci.yml` runs on every pull request and on pushes to `master`:

| Job          | What it checks                                                                                       |
| ------------ | ---------------------------------------------------------------------------------------------------- |
| `backend`    | `./mvnw verify`: unit + PostgreSQL integration tests (Testcontainers) + JaCoCo thresholds            |
| `migrations` | the packaged jar starts on PostgreSQL 15: Flyway migrations apply and Hibernate validates the schema |
| `frontend`   | `npm audit` (production deps), unit tests in headless Chrome, production build                       |
| `docker`     | both images build; Trivy fails on fixable CRITICAL vulnerabilities                                   |
| `secrets`    | gitleaks scans the pushed commits for credentials                                                    |

---

## Database Migrations

The schema is owned by **Flyway** (`src/main/resources/db/migration`). Hibernate runs with `ddl-auto=validate`: it never changes the schema, it only checks at startup that the schema matches the entities.

- **New change:** add `V<n>__<description>.sql`. Never edit a migration that has already been applied.
- **Databases created before Flyway** (by the old `ddl-auto=update`) are handled automatically: they are baselined at version 0, `V1` only creates missing tables, and `V2` converts the old numeric `user_story.status/priority` columns to text.
- **`V3`** enforces one `ACTIVE` sprint per project. If existing data breaks that rule, the backend refuses to start and lists the projects to fix: set their extra sprints to `COMPLETED`, then restart.
- **`V4`** resets `user_story.status` / `task.status` values left `NULL` by an old update bug to `TODO`, then makes both columns `NOT NULL` (default `TODO`).

---

## Authentication

Short-lived access tokens (JWT, 15 min) plus a rotating refresh token in an HttpOnly cookie.

1. **Login / Register**: `POST /api/auth/login`, `POST /api/auth/register`. They return the access token in the body and set the `refresh_token` cookie (`HttpOnly; Secure; SameSite=Strict; Path=/api/auth`, 7 days).
2. **Authorization**: send the access token in the `Authorization: Bearer <token>` header. Tokens are checked for signature, expiry, issuer (`iss`) and audience (`aud`).
3. **Refresh**: `POST /api/auth/refresh` (cookie only) returns a new access token and rotates the refresh token. If an already-used refresh token is presented again more than 30 s later, every session of that user is revoked (token theft).
4. **Logout**: `POST /api/auth/logout` revokes the refresh token and clears the cookie. Changing a password also revokes every other session.
5. **Frontend**: the access token stays in memory (never in `localStorage`). At startup the app restores the session from the cookie, and on a `401` it refreshes once and replays the request.
6. **Rate limiting**: Nginx allows 10 login/register requests per minute per IP (bursts of 5), then returns `429`.

The signing secret `JWT_SECRET` must be at least 32 bytes long, otherwise the backend refuses to start.

---

## Monitoring

The application exposes metrics via Spring Boot Actuator and Micrometer. Prometheus and Grafana are **optional**: their services are commented out in `docker-compose.yml` (uncomment them and set `GRAFANA_ADMIN_PASSWORD` to enable them; `prometheus.yml` is ready).

- **Actuator** runs on the internal management port `8081` (not published). Nginx exposes only `http://localhost/actuator/health`; every other `/actuator/*` path returns 403.
- **Grafana Dashboards** (when enabled): Access at `http://localhost:3000`. Login with `admin` and the password set in `GRAFANA_ADMIN_PASSWORD`.
- **Prometheus Metrics** (when enabled): scraped from `backend:8081/actuator/prometheus` inside the Docker network.

---

## Project Structure

```
├── .env.example             # Template for environment variables
├── docker-compose.yml       # Production stack configuration
├── Dockerfile               # Backend Spring Boot multi-stage Dockerfile
├── nginx.conf               # Nginx reverse proxy configuration
├── prometheus.yml           # Prometheus scraping configuration
├── frontend/                # Angular 20 Source Code
│   ├── Dockerfile           # Frontend multi-stage Dockerfile
│   └── src/                 # Angular components, services, and styling
└── src/                     # Java Spring Boot Source Code
    ├── main/java/...        # Application logic (Controllers, Services, Repositories)
    └── test/java/...        # Unit and Integration Tests
```

---

## Technical Changes & Improvements Made

- **Database Migration**: Replaced MySQL with PostgreSQL for enterprise-grade data management.
- **Authentication**: Added Spring Security and stateless JWT authentication with encrypted passwords (BCrypt).
- **Frontend Architecture**: Built a modern Angular 20 SPA with reactive forms, HTTP interceptors, route guards, and a glassmorphism UI design.
- **Dockerization**: Implemented multi-stage builds for the frontend and backend to optimize image sizes and security.
- **Reverse Proxy**: Configured Nginx to serve static files, reverse-proxy API requests, and add essential security headers.
- **Observability**: Integrated Micrometer, Prometheus, and Grafana for robust production monitoring.
- **Code Quality**: Updated tests and mapping logic, ensuring high coverage and clean isolation between DTOs and Entities.
