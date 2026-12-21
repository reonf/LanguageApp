# 0010. Feature-based entitlements

- **Status:** Accepted
- **Date:** 2026-12-21

## Context

v1 has no payments, but a paid tier may come later: either a subscription or a one-time unlock, with extra sessions,
a higher new-card limit and photo import as candidates. Due reviews must never be paywalled. We want the hook now so
that adding a tier later does not mean hunting for plan checks across the code. The client is untrusted (threat
model B4), so the server must enforce any limit.

## Options considered

1. **Check the plan directly** (`if (user.plan == PRO)`) wherever a feature lives. Simple, but every pricing change
   touches every check, and a one-time unlock does not fit a plan name.
2. **Features per plan in one service.** Code asks "does this user have feature X?"; one service maps plan →
   features. Pricing changes in one place; a one-time unlock becomes another source of features later.
3. **External feature-flag service** (e.g. LaunchDarkly, Unleash). Powerful, but a new dependency and service for a
   single user.

## Decision

Option 2. The backend `EntitlementService` maps each `Plan` to a set of `Feature`s and is the only place that knows
the mapping. `GET /api/me` returns the user's features; the web app checks them with `hasFeature` from
`@languageapp/core`, for display only. In v1 every plan gets every feature. Due reviews have no feature on purpose.

## Consequences

- A paid tier means changing `EntitlementService.featuresFor` (and later adding purchases as a source of features).
- Endpoints that a tier limits must call `EntitlementService` themselves; the client's answer is never trusted.
- The `Feature` list exists in Java and TypeScript until the OpenAPI-generated client (M1 step 7) replaces the
  TypeScript copy.
