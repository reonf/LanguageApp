# 0002. Monorepo with npm workspaces

- **Status:** Accepted
- **Date:** 2026-12-15

## Context

The project has three parts that change together: a Spring Boot backend, a React web app and a shared
TypeScript package (`packages/core`) holding the business logic. A future native app (phase 3) must reuse
`packages/core`. A change such as a new card field often touches all three, so they should be versioned,
reviewed and tested together.

The two TypeScript parts need a way for `web` to depend on `core` without publishing `core` to a registry.

## Options considered

1. **Separate repositories:** clean boundaries, but one feature means coordinated PRs across repos, and
   `core` would have to be published as a package to be shared.
2. **Monorepo, npm workspaces:** one repository; npm links local packages so `web` imports `core` like a
   library. npm ships with Node, so no extra tool. Downside: npm hoists dependencies to a shared
   `node_modules`, so code can accidentally import a package it never declared (a "phantom dependency").
3. **Monorepo, pnpm workspaces:** faster and strict (no phantom dependencies), but an extra tool, and
   Expo/React Native needs `node-linker=hoisted`, which gives up much of the strictness.

## Decision

A monorepo with **npm workspaces**:

```
backend/         Spring Boot (Maven/Gradle, outside the npm workspaces)
web/             React PWA, a workspace
packages/core/   Shared TypeScript logic, a workspace
docs/            ADRs, glossary, progress log
```

The root `package.json` declares the workspaces and holds the shared tooling (TypeScript, ESLint, Prettier).
The Node version is pinned in `.nvmrc` and `engines`. Phantom dependencies are caught by an ESLint rule
instead of by the package manager.

## Consequences

- One `npm install` at the root sets up all TypeScript packages; one PR can change backend, core and web.
- `web` depends on `core` by name, so the import path stays the same if `core` is ever published.
- CI must build and test each part; a change in `core` can break `web`, which is exactly what CI should
  catch.
- Switching to pnpm later is a small change if the number of packages grows.
