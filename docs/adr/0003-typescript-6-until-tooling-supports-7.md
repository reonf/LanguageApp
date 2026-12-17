# 0003. TypeScript 6 until the tooling supports TypeScript 7

- **Status:** Accepted
- **Date:** 2026-12-17

## Context

TypeScript 7.0, the compiler rewritten in Go (roughly 10× faster), is the current `latest` release. The
project lints TypeScript with `typescript-eslint`, which reads code through the `typescript` package. Its
current version (8.76) declares support for TypeScript `>=4.8.4 <6.1.0` only.

## Options considered

1. **TypeScript 7.0 everywhere:** fastest compiler, but `typescript-eslint` is unsupported with it, so lint
   failures could be caused by the tooling rather than the code.
2. **TypeScript 7 for `tsc`, TypeScript 6 for ESLint:** two compiler versions in one repository; confusing,
   and the two could disagree about the same code.
3. **TypeScript 6.0 everywhere:** fully supported by every tool. TypeScript 6 was released as the bridge to
   7, with the same language rules and defaults, so upgrading later is mostly a version bump.

## Decision

Use **TypeScript 6.0** (`^6.0.3`, which never upgrades to 7 on its own). The compile speed difference does not
matter at this project's size.

## Consequences

- All tooling works in a supported configuration.
- Follow-up: upgrade to TypeScript 7 once `typescript-eslint` supports it (Dependabot, set up in M0, will
  show new versions). That upgrade gets a new ADR superseding this one.
