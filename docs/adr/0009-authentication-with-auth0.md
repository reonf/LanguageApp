# 0009. Authentication with Auth0

- **Status:** Accepted
- **Date:** 2026-12-18

## Context

Users register and log in with email and password, and their data syncs between a phone and a laptop. The app is
an offline-first PWA, a native app (Expo) is planned for phase 3, and the backend must take the user's identity only
from a verified token. The original plan was a self-built login: our own register, login and refresh endpoints,
password hashing and refresh-token rotation. Most production teams instead use a managed identity provider, and Reon
has worked with Auth0 before.

## Options considered

1. **Self-built JWT login (Spring Security):** full control and good learning material (password hashing, token
   rotation), but we would own the riskiest code: password storage, reset flows, brute-force protection, token
   revocation.
2. **Server-side sessions with an HttpOnly cookie:** simple and OWASP-recommended for first-party web apps, but a
   poor fit for the native app, and still self-built.
3. **Managed identity provider (Auth0):** registration, login, password reset, brute-force protection, optional
   social login and multi-factor login are provided. The backend only validates tokens. Free up to 25,000 monthly
   active users. Adds an external dependency and vendor lock-in.
4. **Other providers** (AWS Cognito, Keycloak, Clerk, Supabase Auth): comparable; Keycloak must be self-hosted.
   Auth0 has official SDKs for React, React Native and Spring, and matches prior experience.

## Decision

Use **Auth0** as the OpenID Connect identity provider.

- **Web:** `@auth0/auth0-react` with Universal Login (Auth0's hosted login page) and the Authorization Code flow
  with PKCE. The app never sees a password.
- **Token storage:** short-lived access tokens and **refresh token rotation**: each refresh token works once, and
  reusing one revokes the whole family. `cacheLocation: 'localstorage'` so a reload, or a reopen after being offline,
  doesn't force a new login, and because Safari's tracking protection blocks the iframe-based alternative. Tokens
  are therefore reachable by page JavaScript, which makes XSS prevention (CSP, React's escaping, no
  `dangerouslySetInnerHTML`) part of the token protection.
- **Backend:** Spring Security as an **OAuth2 resource server**. It validates each access token's signature
  against Auth0's published keys (JWKS), plus its issuer, audience (our API identifier) and expiry. There are no
  login, password or refresh endpoints.
- **Users:** our `users` table stores the Auth0 subject (`sub`) as a unique key, the email and the `plan`. A row is
  created on the first authenticated API call (just-in-time provisioning). Plans and entitlements stay in our
  database, because payments will change them on our side.
- **Tests:** backend tests use locally created JWTs (Spring Security's test support), never the real Auth0 tenant.
- **Native app (phase 3):** `react-native-auth0`, refresh tokens in the device's secure storage.

## Consequences

- M1 becomes integration work: Auth0 tenant setup, web login, resource server, user provisioning, entitlements and
  the security baseline. Password hashing and our own token rotation are no longer built.
- Login needs a network connection; studying does not. The app remembers the signed-in user locally and syncs once
  tokens can be refreshed again.
- **Risk checked:** login and token renewal in Safari on iOS, especially in the installed home-screen PWA. Tested
  on a real iPhone on 2026-12-19 (M1 login spike, served over an ngrok HTTPS tunnel): login, obtaining an access
  token for our API, reload, closing and reopening Safari, and closing and reopening the home-screen app all kept
  the session; logout worked. Re-test after deployment (M6), because the production origin and the full PWA
  (service worker) differ from the spike. The fallback, if it ever breaks, is an Auth0 custom domain on the app's
  own site.
- The Auth0 tenant configuration lives outside the repository and is documented in `docs/auth0-setup.md`. Domain,
  client ID and audience are not secrets for a public browser app; no client secret is used.
- Deployment (M6) must allow the Auth0 callback and logout URLs for the production origin.
- **Email verification is not required in v1** (decided 2026-12-19): the `email_verified` flag is stored, email is
  never used as an identity or for automatic account linking, and the decision is revisited before a public launch.
  Requiring it later for sync needs an Auth0 Action that adds `email_verified` to the access token.
- Vendor lock-in is limited: the backend relies on standard OpenID Connect and JWT validation, so another
  provider could replace Auth0 by changing configuration and the frontend SDK.
