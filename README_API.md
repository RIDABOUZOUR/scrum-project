# Scrum Project API Documentation

This document provides a comprehensive list of all API endpoints available in the Scrum Project, along with JSON examples for testing in Postman.

## Base URL
- Via Nginx reverse proxy (Docker stack, port 80): `http://localhost/api`
- Direct backend (local `./mvnw spring-boot:run`, or the Docker stack with `docker-compose.dev.yml`): `http://localhost:8080`

All endpoints below are prefixed with `/api`.

## Permissions

Every endpoint except `/api/auth/login`, `/api/auth/register`, `/api/auth/refresh` and `/api/auth/logout` requires a JWT access token (15 min). `refresh` and `logout` use the HttpOnly `refresh_token` cookie instead; see *Authentication* in README.md. System admins (`ROLE_ADMIN`) pass every check below. A denied request returns **403**. A resource that does not belong to the project in the URL returns **404**.

| Resource | Read | Write |
|---|---|---|
| `GET /api/users`, `POST /api/users`, `DELETE /api/users/{id}` | admin | admin |
| `GET/PUT /api/users/{id}` | admin or the user themself | admin or the user themself |
| `PUT /api/users/me/password` (`currentPassword`, `newPassword`) | — | the authenticated user; only an admin can set a password through `PUT /api/users/{id}` |
| `GET /api/users/directory` (id + username only) | any authenticated user | — |
| `GET /api/projects` | only the projects you are a member of (admins see all) | — |
| `POST /api/projects` | — | any authenticated user; the creator becomes `PRODUCT_OWNER` |
| Project `PUT` / `DELETE` | — | `PRODUCT_OWNER` |
| Project details, backlog, epics, stories, sprints, tasks | any project member | — |
| Members (`/projects/{id}/members`) | — | `PRODUCT_OWNER` or `SCRUM_MASTER` |
| Epics: create / update / delete | — | `PRODUCT_OWNER` or `SCRUM_MASTER` |
| User stories: create / delete | — | `PRODUCT_OWNER` or `SCRUM_MASTER` |
| User stories: `PUT` (full replacement) and `PATCH .../{id}/status` | — | any project member |
| Sprints and sprint backlog: all writes | — | `PRODUCT_OWNER` or `SCRUM_MASTER` |
| Tasks: all writes | — | any project member; assignee must be a project member |

**Sprint lifecycle:** `PLANNED → ACTIVE → COMPLETED`, through `POST .../start` and `POST .../complete` only. `PUT` ignores `status`. A project has at most one active sprint. A completed sprint, and its backlog, can no longer be changed. An active sprint cannot be deleted. A rule violation returns **409**.

**User story updates:** `PUT` replaces the story, so omitting `epicId` unlinks the epic. To change only the status, use `PATCH /api/projects/{projectId}/productbacklog/userstories/{id}/status` with `{"status":"DONE"}`.

**Errors** use RFC 7807 (`application/problem+json`): `type`, `title`, `status`, `detail`, plus `error`, `message`, `timestamp`. Validation errors (400) also include `fieldErrors`.

**First admin:** set `ADMIN_USERNAME`, `ADMIN_PASSWORD` (at least 12 characters) and `ADMIN_EMAIL`. The account is created at startup if that username does not exist yet.

---

## 1. User Management (`/api/users`)

### Create User
**POST** `/api/users`

**Example 1 (Basic):**
```json
{
  "username": "john_doe",
  "email": "john.doe@example.com",
  "password": "securePassword123"
}
```

**Example 2 (Complex username):**
```json
{
  "username": "dev_lead_2024",
  "email": "lead.dev@company.com",
  "password": "anotherPass987"
}
```

### Update User
**PUT** `/api/users/{id}`

**Example:**
```json
{
  "username": "john_doe_updated",
  "email": "john.updated@example.com",
  "password": "newSecurePassword123"
}
```

### Delete User
**DELETE** `/api/users/{id}`

### Get All Users
**GET** `/api/users` (Supports pagination: `?page=0&size=10`)

### Get User Details
**GET** `/api/users/{id}`

---

## 2. Project Management (`/api/projects`)

### Create Project
**POST** `/api/projects`

**Example 1 (Standard):**
```json
{
  "name": "E-commerce Platform Refactoring",
  "description": "Upgrading the core engine to support high-traffic events.",
  "startDate": "2024-04-01",
  "endDate": "2024-12-31"
}
```

**Example 2 (Short-term):**
```json
{
  "name": "Quick Fix Sprint",
  "description": "Addressing major bug reports from last release.",
  "startDate": "2024-03-15",
  "endDate": "2024-03-31"
}
```

### Update Project
**PUT** `/api/projects/{id}`

### Delete Project
**DELETE** `/api/projects/{id}`

### Get All Projects
**GET** `/api/projects` (Supports pagination)

### Get Project Details (incl. Backlog and Sprints)
**GET** `/api/projects/{id}`

### Add Member to Project
**POST** `/api/projects/{projectId}/members`

**Example 1 (Scrum Master):**
```json
{
  "userId": 1,
  "roles": ["SCRUM_MASTER"]
}
```

**Example 2 (Developer & Product Owner):**
```json
{
  "userId": 2,
  "roles": ["DEVELOPER", "PRODUCT_OWNER"]
}
```

---

## 3. Product Backlog (`/api/projects/{projectId}/productbacklog`)

*The Product Backlog is automatically created when a project is initialized.*

### Get Product Backlog Overview
**GET** `/api/projects/{projectId}/productbacklog`

### Get Product Backlog Detailed View
**GET** `/api/projects/{projectId}/productbacklog/details`

---

## 4. Epic Management (`/api/projects/{projectId}/productbacklog/epics`)

### Create Epic
**POST** `/api/projects/{projectId}/productbacklog/epics`

**Example 1:**
```json
{
  "title": "User Authentication & Authorization"
}
```

**Example 2:**
```json
{
  "title": "Product Catalog Implementation"
}
```

### Get Epic Details
**GET** `/api/projects/{projectId}/productbacklog/epics/{id}`

### Delete Epic
**DELETE** `/api/projects/{projectId}/productbacklog/epics/{id}`

### Get All Epics In Project
**GET** `/api/projects/{projectId}/productbacklog/epics` (Supports pagination)

---

## 5. User Story Management (`/api/projects/{projectId}/productbacklog/userstories`)

### Create User Story
**POST** `/api/projects/{projectId}/productbacklog/userstories`

**Example 1 (High Priority):**
```json
{
  "description": "As a user I want to log in So that I can access my private dashboard",
  "priority": "MUST_HAVE",
  "epicId": 1
}
```

**Example 2 (Low Priority, no Epic):**
```json
{
  "description": "As a visitor I want to view products So that I can decide what to buy",
  "priority": "COULD_HAVE"
}
```

### Update User Story
**PUT** `/api/projects/{projectId}/productbacklog/userstories/{id}`

### Delete User Story
**DELETE** `/api/projects/{projectId}/productbacklog/userstories/{id}`

### Get User Story Details
**GET** `/api/projects/{projectId}/productbacklog/userstories/{id}`

### Get All User Stories in Project Backlog
**GET** `/api/projects/{projectId}/productbacklog/userstories` (Supports pagination)

---

## 6. Task Management (`/api/projects/{projectId}/productbacklog/userstories/{userStoryId}/tasks`)

### Create Task
**POST** `/api/projects/{projectId}/productbacklog/userstories/{userStoryId}/tasks`

**Example 1 (Assigned):**
```json
{
  "description": "Implement JWT logic in the Security service",
  "status": "TODO",
  "assignedUserId": 1
}
```

**Example 2 (Unassigned):**
```json
{
  "description": "Write unit tests for the login controller",
  "status": "TODO"
}
```

### Update Task
**PUT** `/api/projects/{projectId}/productbacklog/userstories/{userStoryId}/tasks/{taskId}`

**Example (Move to In Progress):**
```json
{
  "description": "Implement JWT logic in the Security service",
  "status": "IN_PROGRESS",
  "assignedUserId": 1
}
```

### Delete Task
**DELETE** `/api/projects/{projectId}/productbacklog/userstories/{userStoryId}/tasks/{taskId}`

### Get All Tasks for a User Story
**GET** `/api/projects/{projectId}/productbacklog/userstories/{userStoryId}/tasks`

### Get Task Details
**GET** `/api/projects/{projectId}/productbacklog/userstories/{userStoryId}/tasks/{taskId}`

---

## 7. Sprint Management (`/api/projects/{projectId}/sprints`)

### Create Sprint
**POST** `/api/projects/{projectId}/sprints`

**Example:**
```json
{
  "goal": "Implement basic authentication flow",
  "startDate": "2024-04-01",
  "endDate": "2024-04-14",
  "status": "PLANNED"
}
```

### Update Sprint
**PUT** `/api/projects/{projectId}/sprints/{sprintId}`

### Start Sprint (Transitions status to ACTIVE)
**POST** `/api/projects/{projectId}/sprints/{sprintId}/start`

### Complete Sprint (Transitions status to COMPLETED)
**POST** `/api/projects/{projectId}/sprints/{sprintId}/complete`

### Get Sprint Details
**GET** `/api/projects/{projectId}/sprints/{sprintId}`

### Get All Sprints for Project
**GET** `/api/projects/{projectId}/sprints`

### Delete Sprint
**DELETE** `/api/projects/{projectId}/sprints/{sprintId}`

---

## 8. Sprint Backlog Management (`/api/projects/{projectId}/sprints/{sprintId}/backlog`)

### Get Sprint Backlog
**GET** `/api/projects/{projectId}/sprints/{sprintId}/backlog`

### Add User Story to Sprint Backlog
**POST** `/api/projects/{projectId}/sprints/{sprintId}/backlog/stories/{storyId}`
