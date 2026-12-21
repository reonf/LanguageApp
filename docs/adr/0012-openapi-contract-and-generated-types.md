# 0012. OpenAPI contract and generated TypeScript types

- **Status:** Accepted
- **Date:** 2026-12-21

## Context

The backend is Java and the clients are TypeScript (web now, React Native later). Hand-written request and response
types on the client drift from the server silently: a renamed field only shows up as a runtime bug. The OpenAPI spec
was already chosen as the contract (springdoc-openapi in the stack).

## Options considered

- **Code-first vs. spec-first:** write the spec by hand and generate server code from it (spec-first), or generate
  the spec from the Spring controllers (**code-first**). Code-first keeps one source of truth in the code we already
  write; spec-first suits teams where several services share a contract.
- **TypeScript generator:** **openapi-typescript + openapi-fetch** (pure types plus a ~6 kB typed fetch wrapper),
  @hey-api/openapi-ts (a generated function per endpoint; still pre-1.0), or openapi-generator (mature, verbose
  generated classes, needs Java for the web build).

## Decision

Code-first with springdoc, and openapi-typescript + openapi-fetch.

1. springdoc serves the spec at `/v3/api-docs` (behind authentication, no Swagger UI).
2. The spec is committed as `packages/core/openapi.json`; `OpenApiSpecTests` fails if it differs from what the
   code produces.
3. openapi-typescript turns it into `packages/core/src/api/schema.ts` (types only, so core stays platform-free);
   CI fails if that file is out of date.
4. Each app creates its own openapi-fetch client from those types (`web/src/api/apiClient.ts`), with middleware
   that attaches the Auth0 access token.

`npm run api:update` regenerates both files after an endpoint changes.

## Consequences

- API changes show up as a reviewable diff of `openapi.json` in the pull request, and the TypeScript compiler
  flags every client call the change breaks.
- Response fields must be marked required in Java (`@Schema(requiredMode = REQUIRED)`), or the TypeScript types
  make them optional.
- The `CurrentUser` controller parameter is hidden from the spec, because the server fills it from the token.
