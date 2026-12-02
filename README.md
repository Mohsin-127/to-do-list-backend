# To-Do List — Backend

Spring Boot REST API for a personal to-do list, backed by PostgreSQL (Supabase) and versioned with Flyway migrations.

## Tech stack

- **Java 21** / **Spring Boot 4.2.0**
- Spring Web MVC, Spring Data JPA, Spring Security, Bean Validation
- **PostgreSQL** (Supabase) with **Flyway** migrations
- Lombok
- Docker (multi-stage build) — published as [`mohsin145/to-do-list-backend`](https://hub.docker.com/r/mohsin145/to-do-list-backend)

## Features

- Full CRUD for tasks (create, list, update, toggle complete, delete)
- Filtering by `completed`, `priority`, and free-text search `q`
- Priorities (`LOW`, `MEDIUM`, `HIGH`), optional descriptions and due dates
- Bean Validation with a consistent JSON error format
- Flyway-managed schema (`ddl-auto=validate` — the app never alters the schema itself)
- Per-user task scoping via `UserContext` (currently the seeded `demo` user; JWT auth is the next phase)

## API

Base path: `/api/todos`

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/todos?completed=&priority=&q=` | List tasks (all filters optional) |
| `POST` | `/api/todos` | Create a task → `201 Created` |
| `PUT` | `/api/todos/{id}` | Update a task |
| `PATCH` | `/api/todos/{id}/toggle` | Toggle completion |
| `DELETE` | `/api/todos/{id}` | Delete a task → `204 No Content` |

Example request:

```json
{
  "title": "Finish the report",
  "description": "Quarterly numbers",
  "priority": "HIGH",
  "dueDate": "2026-12-10T00:00:00Z"
}
```

Errors return:

```json
{
  "timestamp": "2026-12-02T14:23:15Z",
  "status": 404,
  "error": "Not Found",
  "message": "Todo 42 was not found",
  "details": null
}
```

## Getting started

Prerequisites: JDK 21, and a PostgreSQL database (Supabase is used here).

```bash
# run with the Maven wrapper
./mvnw spring-boot:run
# or
./mvnw -DskipTests package
java -jar target/to-do-list-0.0.1-SNAPSHOT.jar
```

The API starts on <http://localhost:8080>.

Database connection settings live in `src/main/resources/application.properties`. On startup Flyway applies any pending migrations from `src/main/resources/db/migration`.

## Docker

```bash
docker build -t to-do-list-backend .
docker run --rm -p 8080:8080 --name to-do-list-backend to-do-list-backend
```

Or with Compose:

```bash
docker compose up --build
```

The image is a multi-stage build (Maven → JRE 21) and runs as a non-root user.

## Project layout

```
src/main/java/to_do_list
├── common/     # error handling + exception types
├── config/     # security/CORS, demo data seeding
├── todo/       # entity, repository, service, controller, DTOs
└── user/       # user entity, repository, current-user context
src/main/resources
├── application.properties
└── db/migration/   # Flyway V1, V2
```

## Roadmap

- [ ] JWT register/login and a security filter
- [ ] Protect `/api/todos` per authenticated user
- [ ] Replace the temporary `UserContext` demo bridge with the authenticated principal
