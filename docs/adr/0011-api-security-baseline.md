# 0011. API security baseline

- **Status:** Accepted
- **Date:** 2026-12-21

## Context

Before the first real endpoints (cards, M2), the API needs a consistent error format, browser security headers,
a CORS policy for the web app, and protection against request floods (threat model B8, B9, B11).

## Options considered

- **Error format:** Spring's default error JSON, or **RFC 9457 Problem Details** (`application/problem+json`, the
  standard format with built-in Spring support).
- **Rate limiting:** **Bucket4j + Caffeine** (standard token-bucket library; bounded in-memory cache of buckets),
  hand-written token bucket (no dependencies, more code to get right), or only at the hosting edge (not chosen yet).
- **Rate-limit storage:** in memory (one server instance) or a shared store such as Redis (needed only with several
  instances).

## Decision

- RFC 9457 Problem Details for every error. Unexpected exceptions become a generic 500; details are logged only.
- Security headers on every response: Spring Security's defaults (nosniff, `X-Frame-Options: DENY`,
  `Cache-Control: no-store`, HSTS over HTTPS), `Referrer-Policy: no-referrer`, and the strictest
  Content-Security-Policy, because the API serves only JSON: `default-src 'none'; frame-ancestors 'none'`.
- CORS for `/api/**` from configured web-app origins only (`languageapp.cors.allowed-origins`), no credentials.
- Rate limiting with Bucket4j + Caffeine in memory: 120 requests per minute per user (per IP without a token),
  `/actuator/health` exempt, 429 with `Retry-After`.

## Consequences

- With more than one backend instance, the limit becomes per instance; move buckets to Redis then.
- Behind a reverse proxy, IP-based limits need forwarded headers configured (M6).
- Requests with an invalid token are rejected before the rate limiter; token checks are cheap (cached keys).
- The web app's own CSP is set where it is hosted (M6). Request body size caps and sync batch limits arrive with
  the endpoints that accept bodies (M2, M5).
