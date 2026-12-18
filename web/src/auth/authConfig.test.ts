import { describe, expect, it } from "vitest";
import { readAuthConfig } from "./authConfig";

describe("readAuthConfig", () => {
  it("returns the settings when all are present", () => {
    expect(
      readAuthConfig({
        VITE_AUTH0_DOMAIN: "tenant.eu.auth0.com",
        VITE_AUTH0_CLIENT_ID: "client",
        VITE_AUTH0_AUDIENCE: "https://api.example",
      }),
    ).toEqual({
      domain: "tenant.eu.auth0.com",
      clientId: "client",
      audience: "https://api.example",
    });
  });

  it("names every missing setting", () => {
    expect(() =>
      readAuthConfig({
        VITE_AUTH0_DOMAIN: "tenant.eu.auth0.com",
        VITE_AUTH0_AUDIENCE: "",
      }),
    ).toThrow(
      "Missing Auth0 configuration: VITE_AUTH0_CLIENT_ID, VITE_AUTH0_AUDIENCE",
    );
  });
});
