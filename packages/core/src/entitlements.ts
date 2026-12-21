// What the user's plan allows, as reported by the backend (`GET /api/me`).
//
// The server is the authority: it enforces every limit itself. The client uses this only to decide
// what to show (e.g. hide a button the user cannot use), so editing it locally unlocks nothing.
// Code asks `hasFeature(...)` and never checks the plan name, so pricing can change on the server alone.
//
// Plan and Feature come from the types generated from the backend's OpenAPI spec, so they cannot
// drift from the server's enums.
import type { MeResponse } from "./api";

export type Plan = MeResponse["plan"];

export type Feature = MeResponse["features"][number];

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
