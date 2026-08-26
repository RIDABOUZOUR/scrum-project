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
- **Monitoring**: Integrated with Prometheus and Grafana for metrics and observability.

### Technologies Used
- **Frontend**: Angular 20, TypeScript, RxJS, Reactive Forms.
- **Backend**: Java 21, Spring Boot 3.4.5, Spring Security, Spring Data JPA.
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
- *(Optional for local dev without Docker)*: Java 21, Node.js 22+, Maven 3.9+

---

## Installation

### 1. Environment Variables

1. Copy `.env.example` to `.env`:
   ```bash
   cp .env.example .env
   ```
2. Update the `.env` file with secure values. The required variables are:
   - `DB_USERNAME`: Database username.
   - `DB_PASSWORD`: Database password.
   - `JWT_SECRET`: A secure 256-bit secret key used to sign tokens.
   - `JWT_EXPIRATION`: Token validity duration in ms.
   - `CORS_ALLOWED_ORIGINS`: Allowed origins (e.g., `http://localhost`).
   - `GRAFANA_ADMIN_PASSWORD`: Password for Grafana dashboards.

*(Note: Never commit real credentials. The `.env` file is now listed in `.gitignore` and must not be tracked. If it was previously committed, run `git rm --cached .env` and rotate the leaked secrets.)*

### 2. Production Deployment (Docker)

The complete stack is defined in `docker-compose.yml` and can be built and run with a single command.

Build and start the application:
```bash
docker compose up --build -d
```

This will start:
1. **PostgreSQL** on port `5432`
2. **Spring Boot Backend** (Internal, proxied via Nginx)
3. **Nginx & Angular Frontend** on port `80`
4. **Prometheus** (Internal scraping)
5. **Grafana** on port `3000`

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

1. **Start a local PostgreSQL database** or use the Docker one:
   ```bash
   docker compose up -d database
   ```
2. **Run Spring Boot**:
   ```bash
   ./mvnw spring-boot:run
   ```
   *(Ensure environment variables from `.env` are exported in your terminal session)*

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
The backend test suite uses JUnit 5, Mockito, and an H2 in-memory database configured for PostgreSQL compatibility.

**Run tests:**
```bash
./mvnw test -Dspring.profiles.active=test
```

**Generate Coverage Report (JaCoCo):**
```bash
./mvnw clean test jacoco:report
```
*Coverage requirement: At least 70% (enforced by the JaCoCo check in `pom.xml`). The report will be generated at `target/site/jacoco/index.html`.*

---

## Authentication

This application uses stateless JSON Web Tokens (JWT).

1. **Login**: `POST /api/auth/login`
2. **Register**: `POST /api/auth/register`
3. **Authorization**: Include the token in the `Authorization` header:
   `Authorization: Bearer <token>`
4. **Roles**: Access control is managed via Spring Security roles (`ROLE_USER`, `ROLE_ADMIN`).
5. **Logout**: Managed on the client side by removing the token from `localStorage`.

*Invalid or expired tokens will result in a `401 Unauthorized` JSON response.*

---

## Monitoring

The application exposes metrics via Spring Boot Actuator which are scraped by Prometheus and visualized by Grafana.

- **Actuator Health**: `http://localhost/actuator/health` (Proxied via Nginx)
- **Grafana Dashboards**: Access at `http://localhost:3000`. Login with `admin` and the password set in `GRAFANA_ADMIN_PASSWORD`.
- **Prometheus Metrics**: The raw metrics endpoint is `/actuator/prometheus`.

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
