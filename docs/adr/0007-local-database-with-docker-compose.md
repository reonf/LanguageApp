# 0007. Local database with Docker Compose, Flyway and Testcontainers

- **Status:** Accepted
- **Date:** 2026-12-17

## Context

The backend needs PostgreSQL for development and tests, with Flyway owning the schema. Decisions were needed on
the PostgreSQL version, what Docker Compose runs, how the backend finds the database, and how tests get one.

## Options considered

**PostgreSQL version**

1. **`postgres:18-alpine`:** a mature major version, supported by Flyway and hosting providers; small image.
2. **`postgres:19-alpine`:** newest major (19.0); Flyway and free hosting tiers may lag behind.
3. **`postgres:18` (Debian):** larger image, glibc instead of musl.

**What Compose runs**

1. **PostgreSQL only:** the backend runs with `./mvnw spring-boot:run` (fast restarts, debugger). A backend
   Dockerfile follows when deploying (M6).
2. **PostgreSQL and backend:** one command starts the stack, but every code change needs an image rebuild.

**How the backend finds the database**

1. **Explicit configuration:** `application.yml` holds development defaults; deployments override them with
   `SPRING_DATASOURCE_*` environment variables. Compose is started by hand.
2. **Spring Boot Docker Compose support:** starts Compose automatically and wires the connection; convenient but
   implicit, and one more dependency.

## Decision

- **`postgres:18-alpine`**, the same image in `docker-compose.yml` and in tests.
- **Compose runs PostgreSQL only**, bound to `127.0.0.1`, with a named volume and a `pg_isready` health check.
- **Explicit configuration.** The development credentials in `application.yml`, `docker-compose.yml` and
  `.env.example` are deliberately non-secret defaults for a database reachable only from localhost. Real
  credentials exist only in deployment environment variables.
- **Flyway owns the schema**; Hibernate runs with `ddl-auto: validate`, and `open-in-view` is off.
- **Testcontainers** for every test that needs a database: a throwaway `postgres:18-alpine` container connected
  via `@ServiceConnection`, so tests never touch the development database.

## Consequences

- Development: `docker compose up -d` before starting the backend. Without a database the backend fails at
  startup (Flyway can't connect) instead of running half-working.
- Docker must run for `./mvnw verify`; GitHub Actions' Ubuntu runners provide it.
- The first test run pulls the PostgreSQL image; each test run adds a few seconds for container startup.
- Schema changes are SQL files in `backend/src/main/resources/db/migration`, never edited once applied.
