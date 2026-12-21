// Public entry point of @languageapp/core: everything other packages may import is exported here.
// Placeholder until M3 adds the real domain types and session engine.
export const CORE_PACKAGE_NAME = "@languageapp/core";

export {
  type Entitlements,
  type Feature,
  type Plan,
  hasFeature,
} from "./entitlements";
export type { MeResponse, paths } from "./api";
