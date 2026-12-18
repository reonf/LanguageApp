import { describe, expect, it } from "vitest";
import { decodeJwtClaims } from "./decodeJwtClaims";

describe("decodeJwtClaims", () => {
  it("decodes base64url payloads, including - and _ characters and missing padding", () => {
    // Payload {"iss":"https://a/","scope":"openid ??>"} encodes to base64url containing '-' or '_'.
    const payload = btoa(
      JSON.stringify({ iss: "https://a/", scope: "openid ??>" }),
    )
      .replace(/\+/g, "-")
      .replace(/\//g, "_")
      .replace(/=+$/, "");
    expect(payload).toMatch(/[-_]/);
    expect(decodeJwtClaims(`header.${payload}.sig`)).toEqual({
      iss: "https://a/",
      scope: "openid ??>",
    });
  });

  it("rejects strings that are not JWTs", () => {
    expect(() => decodeJwtClaims("not-a-token")).toThrow("Not a JWT");
  });
});
