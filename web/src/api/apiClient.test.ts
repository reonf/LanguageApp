import { describe, expect, it, vi } from "vitest";
import { createApiClient, readApiBaseUrl } from "./apiClient";

describe("createApiClient", () => {
  it("sends the access token and returns the typed body", async () => {
    const fetch = vi.fn((request: Request) => {
      void request;
      return Promise.resolve(
        new Response(
          JSON.stringify({
            id: "u1",
            plan: "FREE",
            features: ["PHOTO_IMPORT"],
          }),
          { status: 200, headers: { "Content-Type": "application/json" } },
        ),
      );
    });
    const client = createApiClient({
      baseUrl: "http://api.test",
      getAccessToken: () => Promise.resolve("token-123"),
      fetch: fetch as unknown as typeof globalThis.fetch, // vi.fn's signature is narrower than fetch's overloads
    });

    const { data } = await client.GET("/api/me");

    const request = fetch.mock.calls[0]?.[0];
    expect(request?.url).toBe("http://api.test/api/me");
    expect(request?.headers.get("Authorization")).toBe("Bearer token-123");
    expect(data?.plan).toBe("FREE");
  });

  it("returns no data and the status for an error response", async () => {
    const client = createApiClient({
      baseUrl: "http://api.test",
      getAccessToken: () => Promise.resolve("expired"),
      fetch: () => Promise.resolve(new Response(null, { status: 401 })),
    });

    const { data, response } = await client.GET("/api/me");

    expect(data).toBeUndefined();
    expect(response.status).toBe(401);
  });
});

describe("readApiBaseUrl", () => {
  it("returns the configured URL", () => {
    expect(readApiBaseUrl({ VITE_API_BASE_URL: "http://localhost:8080" })).toBe(
      "http://localhost:8080",
    );
  });

  it("fails early when it is missing", () => {
    expect(() => readApiBaseUrl({})).toThrow("VITE_API_BASE_URL");
  });
});
