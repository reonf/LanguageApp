# Progress log

## Sessions 1–3 — 2026-12-13 to 2026-12-15: machine setup and M0 step 1

### Done

- Reviewed the project brief; renamed the working title from "Kartenstapel" to **LanguageApp**.
- **Machine setup complete:**
  - WSL 2 (no Linux distribution; Docker Desktop doesn't need one)
  - Node.js v26.15.0 (LTS), npm 11.21.3. Fixed the PowerShell "running scripts is disabled" error with
    `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned`.
  - Temurin JDK 25.0.5.1, `JAVA_HOME` set by the installer
  - Docker Desktop: engine 29.10.1, Compose v5.8.1; `docker run hello-world` works. The engine only came up
    after signing out and starting Docker Desktop.
  - GitHub CLI 2.106.1, logged in as `reonf`. The first `gh auth login` failed with a transient GitHub
    `request_failed` error; a retry worked.
  - Git: `init.defaultBranch main`; email switched to the GitHub noreply address.
  - VS Code extensions: Java pack, Spring Boot pack, ESLint, Prettier, Vitest, Playwright, Container Tools,
    GitHub Actions, EditorConfig. (No IntelliJ; VS Code is used for Java and TypeScript.)
- **M0 plan approved**, 8 steps: repo hygiene, JS workspace root, packages/core, web, backend, Docker Compose,
  CI, wrap-up.
- **M0 step 1 done:** `git init`, `.gitignore`, `.gitattributes` (LF line endings), `.editorconfig`, docs
  skeleton (ADR template, ADR 0001, glossary, ideas), README skeleton. Local-only tool files are excluded via
  `.git/info/exclude`. Public repo created and pushed: https://github.com/reonf/LanguageApp

## Session 4 — 2026-12-17: M0 steps 2 and 3, move to WSL 2

### Done

- **M0 step 2 done and merged** (PR #1, rebase merge). GitHub's web merge recorded the real email as
  committer; fixed by enabling GitHub's email privacy setting and force-pushing the recreated commits.
  - npm workspaces ([ADR 0002](adr/0002-monorepo-with-npm-workspaces.md)); TypeScript 6.0.3, because
    `typescript-eslint` doesn't support 7 yet ([ADR 0003](adr/0003-typescript-6-until-tooling-supports-7.md)).
  - Root `package.json` (workspaces, engines, scripts), `.nvmrc`, `tsconfig.base.json` (strict, no DOM),
    `eslint.config.js`, `.prettierignore`.
  - Dev dependencies: `typescript`, `eslint`, `@eslint/js`, `typescript-eslint`, `prettier`,
    `eslint-config-prettier`, `eslint-plugin-import-x`. Prettier uses its default settings.
  - Verified: `npm run lint` and `npm run format:check` pass; the phantom-dependency rule rejects an
    undeclared import.
- **Moved development into WSL 2** ([ADR 0004](adr/0004-develop-inside-wsl2.md)): Windows Smart App Control
  blocked Rolldown's native binary, so Vitest could not start on Windows.
  - Ubuntu 26.04 LTS (user `reonf`), Node 26.15 via nvm, Temurin 25.0.5.1 via SDKMAN!, GitHub CLI
    2.108 (logged in), Git with the noreply email, Docker Desktop WSL integration enabled.
  - Project now lives at `~/dev/LanguageApp` (Linux file system). The old Windows copy at
    `C:\Users\reonf\Documents\Dev\LanguageApp` is no longer used.
- **M0 step 3 done** on branch `feature/core-package`: `@languageapp/core` (consumed by `web` as TypeScript
  source), Vitest 5.1 declared in core, a tsconfig with no DOM and no ambient `@types`. Verified: test passes;
  `window` and `process` fail to compile in core.

## Session 5 — 2026-12-17: M0 step 4

### Done

- **M0 step 4** on branch `feature/web-app`: the `@languageapp/web` workspace
  ([ADR 0005](adr/0005-web-app-tooling.md)).
  - Scaffolded from the Vite 8 `react-ts` template, then aligned with the root tooling (ESLint instead of
    oxlint, TypeScript 6, strict base tsconfig); demo assets removed. React 19.3, `@vitejs/plugin-react`.
  - Two TypeScript projects: `tsconfig.app.json` (browser, DOM) and `tsconfig.node.json` (`vite.config.ts`).
  - Component tests: Vitest + jsdom + React Testing Library + jest-dom; a smoke test renders `App`, which
    imports from `@languageapp/core`.
  - ESLint switched to type-aware rules (`recommendedTypeChecked`) repo-wide; `react-hooks` and
    `react-refresh` rules for `web/src`.
  - Verified: lint, typecheck, tests (core 1, web 2), production build and format check pass; the dev server
    serves the app; probe files confirmed that `no-floating-promises` and `rules-of-hooks` fire.

- **M0 step 4 merged** (PR #3).
- **M0 step 5** on branch `feature/backend`: the Spring Boot backend
  ([ADR 0006](adr/0006-backend-build-and-formatting.md)).
  - Generated with Spring Initializr: Spring Boot 4.2.0, Java 25, Maven Wrapper (Maven 3.10.2), package
    `io.github.reonf.languageapp`. Starters: Web MVC and Actuator only.
  - `application.yml` exposes only `/actuator/health`, without details.
  - Spotless with Palantir Java Format; its check runs in `./mvnw verify`.
  - Tests (MockMvcTester): health reports `UP`, hides details, other actuator endpoints return 404.
  - Verified: `./mvnw verify` passes (3 tests, format check); the packaged jar starts in about 2 s and
    `/actuator/health` returns `UP`; a misformatted file fails `spotless:check`.

- **M0 step 5 merged** (PR #4).
- **M0 step 6** on branch `feature/postgres`: local database
  ([ADR 0007](adr/0007-local-database-with-docker-compose.md)).
  - `docker-compose.yml`: `postgres:18-alpine` only, bound to `127.0.0.1`, named volume, `pg_isready` health
    check. `.env.example` documents the development settings.
  - Backend: Spring Data JPA, Flyway (+ `flyway-database-postgresql`), PostgreSQL driver. `ddl-auto: validate`,
    `open-in-view: false`. No migrations yet (first one in M1).
  - Tests use Testcontainers (`@ServiceConnection`, same image as Compose); new tests check the PostgreSQL
    version and that Flyway ran.
  - Verified: `./mvnw verify` passes (5 tests); against the Compose database the backend starts, Flyway creates
    its history table, and health is `UP`; without a database the backend fails fast at startup.

- **M0 step 6 merged** (PR #5).
- **M0 step 7** on branch `feature/ci`: CI and supply-chain security
  ([ADR 0008](adr/0008-ci-and-supply-chain-security.md)).
  - `ci.yml`: parallel jobs `web + core` (npm ci, lint, format check, typecheck, test, build) and `backend`
    (`./mvnw -B verify` with Testcontainers). Read-only token, outdated PR runs cancelled.
  - All actions pinned to commit SHAs.
  - `codeql.yml`: CodeQL for Java, TypeScript and the workflows (PRs, main, weekly).
  - `dependabot.yml`: weekly grouped updates for npm, Maven, Actions and the Compose image; TypeScript,
    `@types/node` and PostgreSQL majors ignored.
  - README badges for CI and CodeQL.
  - First GitHub run green: `web + core` 18 s, `backend` 56 s, CodeQL (actions, Java, TypeScript) passed.
  - Repository settings: ruleset "Protect main" (PR only, rebase merges only, `web + core` and `backend`
    required, linear history, no force push or deletion; admins can bypass); Dependabot alerts and security
    updates enabled.

- **M0 step 7 merged** (PR #6), the first merge through the ruleset; CI on `main` green.
- **M0 step 8, wrap-up** on branch `feature/m0-wrap-up`:
  - README: prerequisites, first run, running the app, everyday commands, security summary, ADR index, licence.
  - Licence decided: none for now (all rights reserved); the code stays public to read.
  - Fresh-clone test: cloned `main` from GitHub and followed the README; `npm ci`, all tests, `./mvnw verify`,
    Compose, backend health and the web dev server all worked.
  - `docs/ideas.md`: React Compiler, PostgreSQL 19 upgrade, a single source for the PostgreSQL image tag.
  - Merged as PR #8.
- **First Dependabot PR (#7)**, merged 2026-12-18: Maven Wrapper 3.10.2 → 3.10.3. Dependabot had committed
  `backend/mvnw.cmd` with CRLF line endings, bypassing `.gitattributes`; a renormalising commit on its branch fixed
  it before the merge. The procedure is recorded in ADR 0008.

## M0 retrospective

**Result:** a monorepo with a React web app, a platform-free core package and a Spring Boot backend with
PostgreSQL. CI, CodeQL and Dependabot run on GitHub, and `main` only accepts green pull requests. There are 8 ADRs.

**Went well**

- Small steps with one PR each kept every change reviewable; rebase merges give a readable history on `main`.
- Throwaway "probe" files proved that guard rails actually fire (no-DOM core, phantom dependencies, floating
  promises, rules of hooks, Spotless), instead of assuming they do.
- Testcontainers from the start: tests use the same PostgreSQL as development and production.

**Hurt**

- Windows: script execution policy, then Smart App Control blocking native Node binaries, which forced the
  move to WSL 2 (ADR 0004).
- GitHub's web merge recorded the private email as committer (PR #1); fixed with the email privacy setting.
- Tool versions newer than their ecosystem: TypeScript 7 (ADR 0003), and the Vite template's switch to oxlint.

**Lessons**

- Check the newest versions before choosing, but prefer what the surrounding tools support.
- Verify on a clean machine (fresh clone, CI), not only in the working copy.

## Session 6 — 2026-12-18: M1 starts with Auth0

### Done

- Merged the first Dependabot PR (#7) after fixing its line endings, and the progress note (#9).
- **Authentication decided: Auth0** instead of a self-built login
  ([ADR 0009](adr/0009-authentication-with-auth0.md)). Universal Login with PKCE, `@auth0/auth0-react`, refresh
  token rotation, Spring Security as an OAuth2 resource server, just-in-time user provisioning, `plan` kept in our
  database. Tenant settings documented in [auth0-setup.md](auth0-setup.md).

- **Auth0 dev tenant created** (`languageapp-dev`, EU) following `docs/auth0-setup.md`. Found and documented a
  missing step: the API must authorize the SPA for user access ("Application Access"), otherwise login fails with
  "not authorized to access resource server".
- **M1 step 1 (login spike)** on branch `feature/auth0-login`, not yet pushed:
  - `@auth0/auth0-react` with refresh token rotation and `localStorage` cache, no iframe fallback.
  - Spike UI: log in/out, signed-in email, access-token audience and expiry. UI strings in `src/i18n/strings.ts`.
  - Public dev-tenant settings committed in `web/.env.development` (`.gitignore` exception); typed `import.meta.env`.
  - Minimal `manifest.webmanifest` (`display: standalone`) for the home-screen test; ngrok hosts allowed in Vite.
  - Denied the advert-only postinstall script of `browser-tabs-lock` (`allowScripts` in `package.json`).
  - 11 web tests (Auth0 mocked). Laptop test passed: sign-up, login, access token with our audience, reload.
  - Lesson: test login in a real browser; VS Code's preview browser kept stale state.
  - **iPhone test passed** (2026-12-19, via ngrok): Safari login, access token, reload, reopen; home-screen app
    login, reopen after closing, logout. ADR 0009's open risk is checked; re-test after deployment (M6).

- Merged PR #11 (login spike), 2026-12-19.
- **Email verification decided:** not required in v1; revisit before public launch (recorded in ADR 0009).
- **M1 step 2 (threat model)** on branch `feature/threat-model`: `docs/security/threat-model.md` with a Mermaid
  data-flow diagram, assets, actors, assumptions, a STRIDE table per trust boundary (TB1 Auth0, TB2 API, TB3
  database, TB4 device, TB5 supply chain) with status per mitigation, and accepted risks. Draft for Reon's review.

### Next

- Merged the threat model (PR #12). Reon asked for less setup ceremony: the original M1 plan stays, but setup work is
  done with brief reports instead of step-by-step involvement.

## Session 7 — 2026-12-21: M1 step 3 (backend resource server)

### Done

- Spring Security as an OAuth2 resource server (`backend/.../auth/`): every request needs a valid Auth0 access token
  except `GET /actuator/health`. Stateless, CSRF off (bearer tokens, not cookies).
- Token checks: RS256 signature against Auth0's JWKS (fetched lazily, so startup needs no network), `iss`, `aud`
  (`https://api.languageapp`) and `exp`. Settings in `languageapp.auth.*`, validated at startup.
- `GET /api/me` returns the token's subject (becomes the real user endpoint in step 4).
- Tests mint tokens with a throwaway RSA key and use the production validation rules: valid token accepted; missing,
  expired, wrong audience, wrong issuer, untrusted key, `alg: none` and tampered tokens rejected with 401. Threat
  B1 is now ✅. Actuator endpoints other than health: 401 without a token, 404 with one.

- Merged PR #13; dismissed CodeQL's "CSRF disabled" alert as a false positive (bearer tokens, no cookies).

### M1 step 4 (users and just-in-time provisioning)

- First migration `V1__create_users.sql`: `id`, `auth0_subject` (unique), `plan` (`FREE`/`PRO`, default `FREE`),
  `created_at`. No `email` column yet: access tokens carry no email, and no v1 feature needs one. Add it with an
  Auth0 Action claim when a feature does.
- `user/` package: `AppUser` entity, `UserRepository` with a race-safe `INSERT ... ON CONFLICT DO NOTHING`,
  `UserProvisioningService`, and a `CurrentUser` controller parameter that comes only from the verified token.
- `GET /api/me` now returns `{id, plan}` (DTO; the Auth0 subject stays on the server).
- Tokens must carry a non-empty `sub` of at most 255 characters.
- Tests: first request creates a FREE user, repeat requests reuse it, each subject gets its own user, 8 simultaneous
  first requests create exactly one row. The two-user (alice/bob, expect 404) pattern is documented in
  `UserProvisioningTests` and gets its first real use with cards in M2. 22 backend tests.

- Merged PR #14.

### M1 step 5 (entitlements)

- Feature-based entitlements ([ADR 0010](adr/0010-feature-based-entitlements.md)): backend `Feature` enum
  (`EXTRA_SESSIONS`, `HIGHER_NEW_CARD_LIMIT`, `PHOTO_IMPORT`) and `EntitlementService` mapping plan → features. v1:
  every plan gets everything. Due reviews are deliberately not a feature.
- `GET /api/me` now returns `{id, plan, features}`.
- `@languageapp/core`: `Entitlements` type and `hasFeature` (false while unknown), display only. The web app starts
  calling `/api/me` once CORS (step 6) and the generated client (step 7) exist.

- Merged PR #15.

### M1 step 6 (security baseline)

- [ADR 0011](adr/0011-api-security-baseline.md). `SecurityConfig` moved to a new `security/` package.
- RFC 9457 Problem Details for all errors (`error/ApiExceptionHandler`); unexpected errors return a generic 500.
- Security headers: Spring defaults plus an API CSP (`default-src 'none'; frame-ancestors 'none'`) and
  `Referrer-Policy: no-referrer`.
- CORS for `/api/**` from `languageapp.cors.allowed-origins` (default `http://localhost:5173`).
- Rate limiting: Bucket4j + Caffeine (approved), 120 requests/minute per user or IP, health exempt, 429 +
  `Retry-After`.
- Tests: headers, HSTS over HTTPS, CORS allowed/rejected, 404 and 500 as Problem Details without internals, rate
  limit per user and per IP. 37 backend tests.
- Deferred on purpose: body size cap (M2, first endpoints with bodies), web-app CSP (M6 hosting), forwarded headers
  for real client IPs (M6).

- Merged PR #16 (CodeQL CSRF alert re-raised after the file move; dismissed again as a false positive).

### M1 step 7 (OpenAPI contract and typed client)

- [ADR 0012](adr/0012-openapi-contract-and-generated-types.md): springdoc (code-first) → committed
  `packages/core/openapi.json` → openapi-typescript types in `packages/core/src/api/schema.ts` → openapi-fetch client
  in the web app. Dependencies approved: springdoc-openapi 3.3.0, openapi-typescript, openapi-fetch.
- Drift checks: `OpenApiSpecTests` (spec vs. Java code) and a CI step (types vs. spec). `npm run api:update`
  regenerates both.
- `Plan`/`Feature` in core now come from the generated types instead of a hand-written copy.
- The web app shows the plan and features from `GET /api/me` after login (`VITE_API_BASE_URL`).
- Smoke-tested against a running backend: 401 without a token, CORS preflight allowed for the web origin and
  rejected for others. 39 backend tests, 22 web + core tests.

**M1 is complete** once this is merged.

### Next

- Reon: optional browser check (backend + web running, log in, plan shows "FREE").
- M2: card and tag CRUD, offline-first in IndexedDB; backend card endpoints (first real IDOR tests, body size cap).
  Decisions needed at the start: IndexedDB wrapper (Dexie?), routing, styling, state management.

### Open questions

- None open.
