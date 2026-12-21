import { describe, expect, it } from "vitest";
import { type Entitlements, hasFeature } from "./entitlements";

describe("hasFeature", () => {
  const entitlements: Entitlements = {
    plan: "FREE",
    features: ["PHOTO_IMPORT"],
  };

  it("is true for a feature the plan includes", () => {
    expect(hasFeature(entitlements, "PHOTO_IMPORT")).toBe(true);
  });

  it("is false for a feature the plan lacks", () => {
    expect(hasFeature(entitlements, "EXTRA_SESSIONS")).toBe(false);
  });

  it("is false while entitlements are not loaded", () => {
    expect(hasFeature(undefined, "PHOTO_IMPORT")).toBe(false);
  });
});
