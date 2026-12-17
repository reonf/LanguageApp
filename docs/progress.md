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

## Session 4 — 2026-12-17: M0 step 2

### Done

- **M0 step 2 done** on branch `feature/foundation-root`:
  - npm workspaces ([ADR 0002](adr/0002-monorepo-with-npm-workspaces.md)); TypeScript 6.0.3, because
    `typescript-eslint` doesn't support 7 yet ([ADR 0003](adr/0003-typescript-6-until-tooling-supports-7.md)).
  - Root `package.json` (workspaces, engines, scripts), `.nvmrc`, `tsconfig.base.json` (strict, no DOM),
    `eslint.config.js`, `.prettierignore`.
  - Dev dependencies: `typescript`, `eslint`, `@eslint/js`, `typescript-eslint`, `prettier`,
    `eslint-config-prettier`, `eslint-plugin-import-x`. Prettier uses its default settings.
  - Verified: `npm run lint` and `npm run format:check` pass; the phantom-dependency rule rejects an
    undeclared import.

### Next

- Open and merge the PR for step 2.
- M0 step 3: `packages/core` (TypeScript library, Vitest, DOM-free tsconfig). Consider switching ESLint to
  type-aware rules (`recommendedTypeChecked`) once a package tsconfig exists.

### Open questions

- Licence for the public repo (no licence = all rights reserved; fine for now).
