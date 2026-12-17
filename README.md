# LanguageApp

[![CI](https://github.com/reonf/LanguageApp/actions/workflows/ci.yml/badge.svg)](https://github.com/reonf/LanguageApp/actions/workflows/ci.yml)
[![CodeQL](https://github.com/reonf/LanguageApp/actions/workflows/codeql.yml/badge.svg)](https://github.com/reonf/LanguageApp/actions/workflows/codeql.yml)

An offline-first German vocabulary app that combines a swipe-based card game with the
[FSRS](https://github.com/open-spaced-repetition) spaced-repetition algorithm, so words come back across
days instead of being drilled once and forgotten.

> **Status:** early development (milestone M0: project scaffold). Not usable yet.

## Tech stack

| Part           | Technology                                                                   |
| -------------- | ---------------------------------------------------------------------------- |
| Web app        | React, TypeScript, Vite, installable as a PWA, IndexedDB for offline storage |
| Shared logic   | Framework-agnostic TypeScript package (`packages/core`)                      |
| Backend        | Java 25, Spring Boot, PostgreSQL, Flyway                                     |
| Infrastructure | Docker Compose, GitHub Actions                                               |

## Repository layout

```
backend/         Spring Boot API (accounts, sync)
web/             React PWA (UI only)
packages/core/   Shared TypeScript logic: domain types, session engine, scheduling, sync
docs/            Architecture decisions (adr/), glossary, progress log
```

## Getting started

_Full prerequisites coming in M0._ Web app and shared package (needs Node.js 26):

```sh
npm install          # install all workspaces
npm run dev -w web   # start the web app on http://localhost:5173
npm test             # run all tests
npm run lint         # lint the whole repo
```

Backend (needs Java 25 and Docker; Maven is downloaded by the wrapper):

```sh
cp .env.example .env     # local database settings (optional: the defaults work)
docker compose up -d     # start PostgreSQL in the background
cd backend
./mvnw spring-boot:run   # start the API on http://localhost:8080
./mvnw verify            # compile, test (needs Docker) and check formatting
./mvnw spotless:apply    # format the Java code
docker compose down      # stop PostgreSQL (data is kept)
```

## Architecture

_Coming later: architecture diagram and the offline-first sync design._

## Security

_Coming in M1: summary of the security approach._

## Architecture decisions

See [docs/adr](docs/adr/).
