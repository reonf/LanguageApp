// What the user's plan allows, as reported by the backend (`GET /api/me`).
//
// The server is the authority: it enforces every limit itself. The client uses this only to decide
// what to show (e.g. hide a button the user cannot use), so editing it locally unlocks nothing.
// Code asks `hasFeature(...)` and never checks the plan name, so pricing can change on the server alone.
//
// These names mirror the backend's Feature enum. Step 7 (generated API client) will replace the
// hand-written copy with types generated from the OpenAPI spec.

export type Plan = "FREE" | "PRO";

export type Feature =
  "EXTRA_SESSIONS" | "HIGHER_NEW_CARD_LIMIT" | "PHOTO_IMPORT";

export interface Entitlements {
  readonly plan: Plan;
  readonly features: readonly Feature[];
}

/**
 * Whether the user's plan includes `feature`. Returns false while entitlements are unknown
 * (not loaded yet), so a gated control stays hidden rather than flashing up and disappearing.
 * Due reviews are never gated and must not be checked through this function.
 */
export function hasFeature(
  entitlements: Entitlements | undefined,
  feature: Feature,
): boolean {
  return entitlements?.features.includes(feature) ?? false;
}
