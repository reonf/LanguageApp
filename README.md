# LanguageApp

[![CI](https://github.com/reonf/LanguageApp/actions/workflows/ci.yml/badge.svg)](https://github.com/reonf/LanguageApp/actions/workflows/ci.yml)
[![CodeQL](https://github.com/reonf/LanguageApp/actions/workflows/codeql.yml/badge.svg)](https://github.com/reonf/LanguageApp/actions/workflows/codeql.yml)

An offline-first German vocabulary app that combines a swipe-based card game with the
[FSRS](https://github.com/open-spaced-repetition) spaced-repetition algorithm, so words come back across
days instead of being drilled once and forgotten.

> **Status:** early development. Milestone M0 (project scaffold, local infrastructure, CI) is complete; M1
> (accounts and the security baseline) is next. Not usable yet.

## Tech stack

| Part           | Technology                                                                   |
| -------------- | ---------------------------------------------------------------------------- |
| Web app        | React, TypeScript, Vite, installable as a PWA, IndexedDB for offline storage |
| Shared logic   | Framework-agnostic TypeScript package (`packages/core`)                      |
| Backend        | Java 25, Spring Boot, PostgreSQL, Flyway                                     |
| Testing        | Vitest, React Testing Library, JUnit 5, Testcontainers                       |
| Infrastructure | Docker Compose, GitHub Actions, CodeQL, Dependabot                           |

## Repository layout

```
backend/            Spring Boot API (accounts, sync)
web/                React PWA (UI only)
packages/core/      Shared TypeScript logic: domain types, session engine, scheduling, sync
docs/               Architecture decisions (adr/), glossary, progress log, ideas
.github/            CI workflows (build, test, CodeQL) and Dependabot configuration
docker-compose.yml  Local PostgreSQL for development
```

## Getting started

### Prerequisites

| Tool    | Version | Notes                                                                        |
| ------- | ------- | ---------------------------------------------------------------------------- |
| Git     | any     |                                                                              |
| Node.js | 26      | Pinned in `.nvmrc`; with [nvm](https://github.com/nvm-sh/nvm): `nvm install` |
| Java    | 25      | Any JDK 25, e.g. Eclipse Temurin. Maven itself is downloaded by `./mvnw`     |
| Docker  | recent  | For the development database and the backend tests (Testcontainers)          |

On Windows, develop inside WSL 2 with the repository on the Linux file system, and enable Docker Desktop's
WSL integration ([ADR 0004](docs/adr/0004-develop-inside-wsl2.md)).

### First run

```sh
git clone https://github.com/reonf/LanguageApp.git
cd LanguageApp
npm ci                     # install the exact dependency versions for all workspaces

npm test                   # web and core tests
(cd backend && ./mvnw verify)   # backend build and tests (starts a throwaway PostgreSQL in Docker)
```

### Running the app

```sh
docker compose up -d                     # start PostgreSQL in the background
(cd backend && ./mvnw spring-boot:run)   # API on http://localhost:8080 (health: /actuator/health)
npm run dev -w web                       # in a second terminal: web app on http://localhost:5173
docker compose down                      # stop PostgreSQL when done (data is kept)
```

Log in on the web app (Auth0 dev tenant, see [docs/auth0-setup.md](docs/auth0-setup.md)); it then shows your plan
and features from `GET /api/me`, which proves the whole chain from login to backend.

The development database settings have working defaults. To change them, copy `.env.example` to `.env`
(git-ignored) and follow the comments in it.

### Everyday commands

| Command                                 | What it does                                                                     |
| --------------------------------------- | -------------------------------------------------------------------------------- |
| `npm run lint`                          | ESLint (type-aware) across the TypeScript code                                   |
| `npm run format` / `format:check`       | Prettier: rewrite / only check formatting                                        |
| `npm run typecheck`                     | TypeScript compiler checks for all workspaces                                    |
| `npm test` / `npm run build`            | Tests / production build for all workspaces                                      |
| `./mvnw verify` (in `backend/`)         | Compile, test and check Java formatting (what CI runs)                           |
| `./mvnw spotless:apply` (in `backend/`) | Format the Java code                                                             |
| `npm run api:update`                    | After changing an endpoint: regenerate the OpenAPI spec and TypeScript API types |

CI runs the same checks on every pull request; `main` only accepts changes that pass them.

## Architecture

_Coming later: architecture diagram and the offline-first sync design._

## Security

The client is treated as untrusted: the server never relies on the frontend for validation, permissions or limits.
Threats and their mitigations are tracked in the [threat model](docs/security/threat-model.md). In place:

- **Authentication** by Auth0 (Universal Login, PKCE, refresh-token rotation). The API is an OAuth2 resource server
  that checks each access token's signature, issuer, audience and expiry; tests cover every rejection case.
- **Authorization:** the user ID comes only from the verified token, never from the request.
- **Entitlements** are decided on the server; the web app only displays them.
- **Errors** follow RFC 9457 Problem Details and never expose internals.
- **Security headers** (strict CSP for the API, HSTS, nosniff, frame and referrer policies) and **CORS** limited to
  the web app's origin.
- **Rate limiting** per user (or IP) with 429 and `Retry-After`.
- **Supply chain:** CodeQL, Dependabot, SHA-pinned GitHub Actions with read-only permissions, secret scanning with
  push protection; secrets only in git-ignored `.env` files.

## Architecture decisions

Significant decisions are recorded as [ADRs](docs/adr/):

1. [Record architecture decisions](docs/adr/0001-record-architecture-decisions.md)
2. [Monorepo with npm workspaces](docs/adr/0002-monorepo-with-npm-workspaces.md)
3. [TypeScript 6 until tooling supports 7](docs/adr/0003-typescript-6-until-tooling-supports-7.md)
4. [Develop inside WSL 2](docs/adr/0004-develop-inside-wsl2.md)
5. [Web app tooling](docs/adr/0005-web-app-tooling.md)
6. [Backend build and formatting](docs/adr/0006-backend-build-and-formatting.md)
7. [Local database with Docker Compose](docs/adr/0007-local-database-with-docker-compose.md)
8. [CI and supply-chain security](docs/adr/0008-ci-and-supply-chain-security.md)
9. [Authentication with Auth0](docs/adr/0009-authentication-with-auth0.md)
10. [Feature-based entitlements](docs/adr/0010-feature-based-entitlements.md)
11. [API security baseline](docs/adr/0011-api-security-baseline.md)
12. [OpenAPI contract and generated TypeScript types](docs/adr/0012-openapi-contract-and-generated-types.md)

## Licence

All rights reserved. The source code is public to read, but no licence to use, copy or distribute it is
granted.
