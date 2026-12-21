# Threat model

- **Last reviewed:** 2026-12-19 (M1, before the backend accepts tokens)
- **Method:** data-flow diagram plus STRIDE per trust boundary
- **Update when:** a new endpoint or data type is added, sync is built (M5), the app is deployed (M6), and before
  photo import (phase 2) or payments

## 1. What are we building?

An offline-first vocabulary PWA. The browser holds the user's cards and review history in IndexedDB and works
without a network. When online it syncs with a Spring Boot API backed by PostgreSQL. Auth0 handles login and
issues access tokens; the API only verifies them ([ADR 0009](../adr/0009-authentication-with-auth0.md)).

```mermaid
flowchart LR
    subgraph device["User's device (user-controlled)"]
        app["Web app (React PWA)"]
        idb[("IndexedDB<br/>cards, reviews")]
        ls[("localStorage<br/>Auth0 tokens")]
        app --- idb
        app --- ls
    end

    subgraph auth0["Auth0 (third party)"]
        login["Universal Login<br/>/authorize, /oauth/token"]
        jwks["JWKS<br/>public keys"]
    end

    subgraph server["Our backend (hosting provider, M6)"]
        api["Spring Boot API<br/>resource server"]
        db[("PostgreSQL<br/>users, cards, events")]
        api --- db
    end

    app -- "TB1: login, PKCE, refresh token" --> login
    app -- "TB2: HTTPS + Bearer access token" --> api
    api -- "fetch public keys (cached)" --> jwks
    api -. "TB3: JDBC" .- db

    subgraph supply["Build and supply chain"]
        deps["npm / Maven / Actions<br/>dependencies"]
        ci["GitHub Actions CI"]
    end
    deps -- "TB5" --> ci
```

Trust boundary TB4 is the device itself: everything stored there can be read and changed by the user and by any
script running in the page.

### Assets

| Asset                                | Why it matters                                                  |
| ------------------------------------ | --------------------------------------------------------------- |
| User accounts (Auth0)                | Takeover gives access to all of a user's data                   |
| Access and refresh tokens            | Bearer credentials: whoever holds one acts as the user          |
| Cards, tags and review history       | The user's learning progress; private, and painful to lose      |
| The `plan` / entitlements            | Future revenue; must not be self-assignable                     |
| Availability of the API and database | Sync is the safety net against Safari evicting local storage    |
| Build pipeline and dependencies      | A compromised dependency runs in every user's browser or server |

### Actors

| Actor                        | Capabilities                                                                  |
| ---------------------------- | ----------------------------------------------------------------------------- |
| Legitimate user              | Uses the app; can also edit their own IndexedDB and replay their own requests |
| Malicious authenticated user | Has a valid token and sends hand-crafted requests with curl, skipping the app |
| Anonymous internet attacker  | Calls the API without a token, probes endpoints, floods requests              |
| Attacker via stored content  | Plants script-like text in a card hoping it runs on another device (XSS)      |
| Compromised dependency       | Malicious code in an npm/Maven package or GitHub Action                       |
| Someone with the device      | A shared or stolen phone or laptop with an active session                     |

### Assumptions

- Auth0 operates its service securely; we configure it correctly (`docs/auth0-setup.md`).
- All network traffic uses HTTPS in production; the hosting provider terminates TLS.
- The user's operating system and browser are not compromised.

## 2–3. What can go wrong, and what are we doing about it?

**Status:** ✅ in place · 🔜 planned (milestone) · ⚠️ accepted risk (section 4)

### TB1: Browser ↔ Auth0 (login)

| ID  | STRIDE | Threat                                                           | Mitigation                                                                        | Status |
| --- | ------ | ---------------------------------------------------------------- | --------------------------------------------------------------------------------- | ------ |
| A1  | S      | Password guessing or credential stuffing                         | Auth0 brute-force protection; password policy (min. length 10, dictionary check)  | ✅     |
| A2  | S      | Stolen authorization code exchanged by an attacker               | Authorization Code flow with PKCE (S256); exact allowed callback URLs             | ✅     |
| A3  | S      | Phishing page imitating our login                                | Login only on Auth0's Universal Login domain; the app never shows a password form | ✅     |
| A4  | S/E    | Account linking by unverified email (when social login is added) | Accounts keyed by Auth0 `sub`, never by email; no automatic linking               | ✅     |
| A5  | I      | Tokens issued to an unauthorized application                     | The API authorizes only `LanguageApp Web` for user access                         | ✅     |

### TB2: Browser ↔ API

| ID  | STRIDE | Threat                                                             | Mitigation                                                                                                     | Status                                             |
| --- | ------ | ------------------------------------------------------------------ | -------------------------------------------------------------------------------------------------------------- | -------------------------------------------------- |
| B1  | S      | Forged, expired or foreign tokens (`alg: none`, other tenant/API)  | Resource server checks signature (JWKS, RS256 only), `iss`, `aud`, `exp`; one test per rejection               | ✅                                                 |
| B2  | I/E    | IDOR: user A reads or edits user B's cards by ID                   | User ID only from the verified token; every query scoped by it; 404 for foreign IDs; scoping test per endpoint | 🔜 M2 (identity part ✅ M1)                        |
| B3  | E      | Mass assignment: `"plan": "PRO"`, `"userId"`, `"source"` in a body | Request DTOs with explicit fields; server-controlled fields never bound                                        | 🔜 M1–M2                                           |
| B4  | E      | Bypassing limits or paid features by editing the client            | Entitlements enforced on the server; the client only displays them                                             | ✅ (hook; limits enforced when added)              |
| B5  | T      | Invalid data: unknown enums, 10 MB strings, `reviewedAt` in 2099   | Bean Validation on every DTO; max lengths; `reviewedAt` window; server-side `receivedAt`                       | 🔜 M2/M5                                           |
| B6  | T      | Fabricated review history (cheating own schedule)                  | Only affects the user's own data; validated ranges; server keeps `receivedAt`                                  | ⚠️                                                 |
| B7  | T      | Replayed or duplicated sync requests                               | Idempotency on client-generated event UUIDs, unique per user; foreign UUIDs rejected                           | 🔜 M5                                              |
| B8  | D      | Huge sync batches, request floods                                  | Body size cap, max events per batch with pagination, rate limiting per user/IP                                 | ✅ rate limit (M1) / 🔜 body cap, batch size M2/M5 |
| B9  | I      | Error responses leak stack traces or internals                     | RFC 9457 Problem Details with generic messages; details only in server logs; no tokens in logs                 | ✅                                                 |
| B10 | I      | Actuator or other internal endpoints exposed                       | Only `/actuator/health`, without details; tested                                                               | ✅                                                 |
| B11 | S/T    | Another website calls the API with the user's browser (CORS abuse) | CORS allows only our frontend origin; bearer tokens (not cookies) are not sent automatically                   | ✅                                                 |
| B12 | R      | A user disputes a change ("I never deleted that")                  | Append-only review events; soft deletes with timestamps; server logs with user ID (no content)                 | 🔜 M2/M5                                           |

### TB3: API ↔ PostgreSQL

| ID  | STRIDE | Threat                               | Mitigation                                                                                           | Status     |
| --- | ------ | ------------------------------------ | ---------------------------------------------------------------------------------------------------- | ---------- |
| C1  | T/I    | SQL injection through card text      | Only parameterized queries (Spring Data JPA, named parameters); no string-built SQL                  | 🔜 M2      |
| C2  | I      | Database reachable from the internet | Dev: bound to `127.0.0.1`. Production: private network or provider firewall, TLS                     | ✅ / 🔜 M6 |
| C3  | I      | Database credentials leaked          | Dev credentials only open a localhost database; production credentials only in environment variables | ✅ / 🔜 M6 |
| C4  | T      | Schema drift or manual changes       | Flyway owns the schema; Hibernate `ddl-auto: validate`                                               | ✅         |

### TB4: The device (IndexedDB, localStorage)

| ID  | STRIDE | Threat                                                        | Mitigation                                                                                                                | Status                          |
| --- | ------ | ------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------- | ------------------------------- |
| D1  | I/S    | XSS steals tokens from `localStorage`                         | React escaping; no `dangerouslySetInnerHTML`; strict Content-Security-Policy; refresh token rotation with reuse detection | ⚠️ / 🔜 web CSP at M6 (hosting) |
| D2  | T      | Stored XSS: card text with `<script>` syncs to another device | Text stored and rendered as plain text; React escaping; CSP                                                               | 🔜 M2                           |
| D3  | T      | User edits IndexedDB to change `plan` or limits               | Local values are display-only; the server decides (see B4)                                                                | ✅ (display-only, ADR 0010)     |
| D4  | I      | Someone uses a shared or stolen device with an active session | Logout ends app and Auth0 sessions; refresh tokens expire (30 days idle, 90 days max)                                     | ⚠️                              |
| D5  | D      | Safari evicts local storage of an unused web app              | `navigator.storage.persist()`; server sync as the safety net                                                              | 🔜 M5/M6                        |

### TB5: Build and supply chain

| ID  | STRIDE | Threat                                           | Mitigation                                                                                            | Status |
| --- | ------ | ------------------------------------------------ | ----------------------------------------------------------------------------------------------------- | ------ |
| E1  | T      | Vulnerable or malicious npm/Maven dependency     | Dependabot alerts and updates; lockfile with `npm ci`; install scripts need approval (`allowScripts`) | ✅     |
| E2  | T      | A GitHub Action's tag is moved to malicious code | Actions pinned to commit SHAs; read-only workflow permissions; `persist-credentials: false`           | ✅     |
| E3  | I      | Secrets committed to the repository              | Secret scanning with push protection; `.env` files ignored; web config holds only public values       | ✅     |
| E4  | T      | Vulnerable code merged unnoticed                 | CodeQL on every PR; CI required by the `main` ruleset                                                 | ✅     |

## 4. Accepted risks

| ID  | Risk                                                                   | Why accepted                                                                                                                 | Revisit                            |
| --- | ---------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------- | ---------------------------------- |
| D1  | An XSS bug would let page JavaScript read the tokens in `localStorage` | Required for Safari and offline reloads (ADR 0009); mitigated by CSP, React escaping, short-lived access tokens and rotation | M6 (CSP review)                    |
| B6  | A user can fabricate their own review history                          | Harms only their own schedule; no other user is affected                                                                     | If stats or leaderboards are added |
| D4  | A shared device stays signed in for up to 30 days of inactivity        | Normal for consumer apps; the user can log out                                                                               | Before public launch               |
| —   | Email addresses are not verified                                       | v1 has a single user; accounts are keyed by `sub`, so an unverified email grants nothing                                     | Before public launch (M6)          |

## 5. Did we do a good job?

Each mitigation marked 🔜 gets a test when it is built: the backend security tests (token rejections, IDOR
scoping, mass assignment, payload limits, rate limits) are listed in the M1–M5 steps and referenced here by ID once
they exist. This document is reviewed at every milestone end.
