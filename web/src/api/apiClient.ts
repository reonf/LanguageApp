// Typed HTTP client for our backend. openapi-fetch reads the generated `paths` type from
// @languageapp/core, so `client.GET("/api/me")` knows the URL exists and what the response looks like.
// A wrong path or a misread field is a compile error, not a runtime surprise.
import type { paths } from "@languageapp/core";
import createClient, { type Client, type Middleware } from "openapi-fetch";

export type ApiClient = Client<paths>;

export interface ApiClientOptions {
  /** Backend origin, e.g. http://localhost:8080 (VITE_API_BASE_URL). */
  baseUrl: string;
  /** Returns a current Auth0 access token; the Auth0 SDK refreshes it when needed. */
  getAccessToken: () => Promise<string>;
  /** Replaces the global fetch, for tests. */
  fetch?: typeof globalThis.fetch;
}

export function createApiClient(options: ApiClientOptions): ApiClient {
  const client = createClient<paths>({
    baseUrl: options.baseUrl,
    ...(options.fetch ? { fetch: options.fetch } : {}),
  });

  // Middleware runs before every request: attach the bearer token in one place instead of per call.
  const bearerToken: Middleware = {
    async onRequest({ request }) {
      request.headers.set(
        "Authorization",
        `Bearer ${await options.getAccessToken()}`,
      );
      return request;
    },
  };
  client.use(bearerToken);
  return client;
}

/** Reads the backend URL from the Vite environment and fails early if it is missing. */
export function readApiBaseUrl(
  env: Pick<ImportMetaEnv, "VITE_API_BASE_URL">,
): string {
  const baseUrl = env.VITE_API_BASE_URL;
  if (!baseUrl) {
    throw new Error("Missing VITE_API_BASE_URL. See web/.env.development.");
  }
  return baseUrl;
}
