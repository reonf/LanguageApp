# Auth0 setup

The Auth0 tenant is configured in the Auth0 dashboard, outside this repository. This page records the settings the
app relies on, so a new environment (another developer, staging, production) can be set up the same way. See
[ADR 0009](adr/0009-authentication-with-auth0.md) for the reasons. Dashboard menu names may differ slightly
between Auth0 versions.

## 1. Tenant

- Create a tenant per environment, e.g. `languageapp-dev` (development) and later `languageapp` (production).
- **Region: EU**, so user data stays in the EU (GDPR).
- Environment tag: Development (production tenant: Production).

## 2. API (the backend)

Applications → APIs → Create API:

| Setting                          | Value                     | Why                                                                                                                              |
| -------------------------------- | ------------------------- | -------------------------------------------------------------------------------------------------------------------------------- |
| Name                             | LanguageApp API           | Display name only                                                                                                                |
| Identifier (audience)            | `https://api.languageapp` | Goes into the token's `aud` claim; the backend rejects other values. Never changes after creation; doesn't need to be a real URL |
| Signing algorithm                | RS256                     | Asymmetric: the backend verifies with Auth0's public keys, no shared secret                                                      |
| Allow Offline Access             | On                        | Required for refresh tokens                                                                                                      |
| Token expiration (browser flows) | 3600 s                    | Short-lived access tokens; refresh tokens renew them                                                                             |

## 3. Application (the web app)

Applications → Applications → Create Application → **Single Page Web Applications**, name `LanguageApp Web`:

| Setting                           | Value (development)     | Why                                             |
| --------------------------------- | ----------------------- | ----------------------------------------------- |
| Allowed Callback URLs             | `http://localhost:5173` | Where Auth0 may redirect after login            |
| Allowed Logout URLs               | `http://localhost:5173` | Where Auth0 may redirect after logout           |
| Allowed Web Origins               | `http://localhost:5173` | Origins allowed to call Auth0 from the browser  |
| Refresh Token Rotation            | On                      | Single-use refresh tokens with reuse detection  |
| Refresh token inactivity lifetime | 30 days                 | Log in again after a month of not using the app |
| Refresh token absolute lifetime   | 90 days                 | Log in again at least every three months        |

Production adds the deployed origin (M6) to the three URL lists. For testing on a phone during development, add
your personal ngrok dev domain (`https://<name>.ngrok-free.app`) to the same three lists and run `ngrok http 5173`
next to `npm run dev -w web`; the Vite dev server already allows ngrok hosts.

**Authorize the application for the API:** Applications → APIs → LanguageApp API → **Application Access**
(older dashboards: "Applications" / "Machine to Machine Applications"): allow `LanguageApp Web` for **user access**,
without client-credentials access and without scopes. Without this, login fails with `Client "…" is not authorized to
access resource server "https://api.languageapp"`.

**Troubleshooting:** the `/authorize` request can be tested without a browser; a correctly configured tenant answers
with a redirect to `/u/login`, a misconfigured one with an error redirect or an error page:

```sh
curl -s -o /dev/null -w "%{http_code} %{redirect_url}\n" \
  "https://<domain>/authorize?client_id=<client id>&redirect_uri=http%3A%2F%2Flocalhost%3A5173&response_type=code&scope=openid&audience=https%3A%2F%2Fapi.languageapp&code_challenge=E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM&code_challenge_method=S256"
```

Failed logins also appear in the Auth0 dashboard under **Monitoring → Logs**.

The application has **no client secret in use**: a browser app can't keep one. Domain and client ID are public.

## 4. Connections

- **Database** (`Username-Password-Authentication`): enabled for `LanguageApp Web`; password policy at least
  "Good".
- **Social connections:** disable the Google connection Auth0 enables by default (it uses Auth0's shared
  development keys); social login can be added deliberately later.

## 5. Attack protection

Security → Attack Protection: **Brute-force protection** on (blocks an IP after repeated failed logins for one
account). Review breached password detection and bot detection when going to production.

## 6. Values the app needs

| Value          | Example                        | Used by                                            |
| -------------- | ------------------------------ | -------------------------------------------------- |
| Domain         | `languageapp-dev.eu.auth0.com` | Web (SDK), backend (issuer URI)                    |
| Client ID      | `aBc123...`                    | Web (SDK)                                          |
| API identifier | `https://api.languageapp`      | Web (requested audience), backend (audience check) |

None of these are secrets. Where they are configured is decided in the M1 integration steps.
