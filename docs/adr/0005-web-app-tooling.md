# 0005. Web app tooling: Vite React plugin, component tests and type-aware linting

- **Status:** Accepted
- **Date:** 2026-12-17

## Context

The `web` workspace needs a build setup, a way to test React components, and lint rules. The official Vite
template (`create-vite` 9, `react-ts`) now ships oxlint and TypeScript 7, but the repo already uses ESLint
([ADR 0002](0002-monorepo-with-npm-workspaces.md)) and stays on TypeScript 6
([ADR 0003](0003-typescript-6-until-tooling-supports-7.md)). Three choices were open:

- how JSX/TSX is compiled;
- which emulated DOM component tests run in;
- whether ESLint should use type information.

Routing, styling and state management are deliberately left for later milestones.

## Options considered

**JSX compilation**

1. **`@vitejs/plugin-react`:** official default; in Vite 8 it compiles with Oxc (Rust) and needs no Babel.
   Can enable the React Compiler later.
2. **`@vitejs/plugin-react-swc`:** compiles with SWC. Its former speed advantage is gone in Vite 8.

**Test DOM**

1. **jsdom:** the most complete DOM emulation and the default assumed by React Testing Library docs; slower.
2. **happy-dom:** faster, but some browser APIs are missing or behave differently.

**Linting**

1. **Type-aware rules (`recommendedTypeChecked`):** catch bugs such as unawaited promises and unsafe `any`
   use; lint is slower and each file must belong to a tsconfig.
2. **Syntax-only rules (`recommended`):** fast, but miss whole classes of bugs.

## Decision

- Scaffold from the Vite `react-ts` template, then align it with the root tooling: ESLint instead of oxlint,
  root TypeScript 6, strict `tsconfig.base.json`. Demo assets and CSS are removed.
- **`@vitejs/plugin-react`** for JSX.
- **Vitest + jsdom + React Testing Library + jest-dom** for component tests. `user-event` is added when
  interaction tests are needed.
- **Type-aware ESLint rules for the whole repo**, enabled now while there is almost no code to fix. The
  async-heavy code to come (IndexedDB, sync) makes `no-floating-promises` especially valuable. React lint
  rules (`react-hooks`, `react-refresh`) apply to `web/src` only.

## Consequences

- `web` has two TypeScript projects: `tsconfig.app.json` (browser code, DOM types) and `tsconfig.node.json`
  (`vite.config.ts`, Node types), tied together by a solution-style `tsconfig.json`; `tsc -b` checks both.
- Every new TypeScript file must be included in some tsconfig, or ESLint reports a parsing error.
- Plain `.js` config files are linted without type information.
- Vitest's `globals` stay off, so the test setup file registers React Testing Library's cleanup explicitly.
