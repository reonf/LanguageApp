// The API contract, generated from the backend's OpenAPI spec (`npm run api:update` from the repo root).
// Clients pass `paths` to openapi-fetch's createClient<paths>() to get typed requests and responses.
// Only types live here, so core stays platform-free; each app (web now, native later) creates its own client.
import type { components, paths } from "./schema";

export type { components, paths };

/** Body of `GET /api/me`. */
export type MeResponse = components["schemas"]["MeResponse"];
