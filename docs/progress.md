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

### Next

- M0 step 8: wrap-up (README getting-started review, M0 retrospective).
- Open VS Code in WSL mode and install the extensions on the WSL side, if not done yet.

### Open questions

- Licence for the public repo (no licence = all rights reserved; fine for now).
