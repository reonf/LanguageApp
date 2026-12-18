// Reads the Auth0 settings from the Vite environment (web/.env.development locally, the hosting
// platform's build settings in production) and fails early with a clear message if one is missing.

export interface AuthConfig {
  domain: string;
  clientId: string;
  /** API identifier; requested as the access token's `aud` claim (ADR 0009). */
  audience: string;
}

type AuthEnv = Pick<
  ImportMetaEnv,
  "VITE_AUTH0_DOMAIN" | "VITE_AUTH0_CLIENT_ID" | "VITE_AUTH0_AUDIENCE"
>;

export function readAuthConfig(env: AuthEnv): AuthConfig {
  const domain = env.VITE_AUTH0_DOMAIN;
  const clientId = env.VITE_AUTH0_CLIENT_ID;
  const audience = env.VITE_AUTH0_AUDIENCE;

  const missing = [
    domain ? null : "VITE_AUTH0_DOMAIN",
    clientId ? null : "VITE_AUTH0_CLIENT_ID",
    audience ? null : "VITE_AUTH0_AUDIENCE",
  ].filter((name): name is string => name !== null);

  if (!domain || !clientId || !audience) {
    throw new Error(
      `Missing Auth0 configuration: ${missing.join(", ")}. See web/.env.development.`,
    );
  }
  return { domain, clientId, audience };
}
