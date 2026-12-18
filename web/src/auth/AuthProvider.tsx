// Wraps the app in Auth0's provider with the settings chosen in ADR 0009.
import { Auth0Provider } from "@auth0/auth0-react";
import type { ReactNode } from "react";
import type { AuthConfig } from "./authConfig";

interface AuthProviderProps {
  config: AuthConfig;
  children: ReactNode;
}

export function AuthProvider({ config, children }: AuthProviderProps) {
  return (
    <Auth0Provider
      domain={config.domain}
      clientId={config.clientId}
      authorizationParams={{
        // Auth0 sends the user back here after login (must be in "Allowed Callback URLs").
        redirect_uri: window.location.origin,
        // Ask for an access token for our API, not just for Auth0's userinfo endpoint.
        audience: config.audience,
      }}
      // Refresh token rotation instead of the hidden-iframe renewal that Safari blocks.
      useRefreshTokens
      // Never fall back to the iframe: on Safari it fails anyway, and a clear "log in again" is better.
      useRefreshTokensFallback={false}
      // Keep tokens across reloads and offline restarts (trade-off and mitigations in ADR 0009).
      cacheLocation="localstorage"
    >
      {children}
    </Auth0Provider>
  );
}
