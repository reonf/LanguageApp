import { useAuth0 } from "@auth0/auth0-react";
import { fireEvent, render, screen } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { App } from "./App";

// Replace the Auth0 SDK with a fake: tests must never contact the real tenant.
vi.mock("@auth0/auth0-react", () => ({ useAuth0: vi.fn() }));
// The account panel calls the backend; covered by its own tests (api/AccountInfo.test.tsx).
vi.mock("./api/useMe", () => ({ useMe: () => ({ status: "loading" }) }));

type Auth0State = ReturnType<typeof useAuth0>;

function mockAuth0(state: Partial<Auth0State>) {
  const full = {
    isLoading: false,
    isAuthenticated: false,
    user: undefined,
    error: undefined,
    loginWithRedirect: vi.fn(),
    logout: vi.fn(),
    getAccessTokenSilently: vi.fn(),
    ...state,
  };
  // The real return type has many more members than the component uses.
  vi.mocked(useAuth0).mockReturnValue(full as unknown as Auth0State);
  return full;
}

/** Builds an unsigned JWT-shaped string; enough for the display-only decoder. */
function fakeJwt(claims: object): string {
  const encode = (value: object) =>
    btoa(JSON.stringify(value))
      .replace(/\+/g, "-")
      .replace(/\//g, "_")
      .replace(/=+$/, "");
  return `${encode({ alg: "RS256" })}.${encode(claims)}.signature`;
}

describe("App", () => {
  beforeEach(() => {
    vi.mocked(useAuth0).mockReset();
  });

  it("renders the app title and content from the core package", () => {
    mockAuth0({});
    render(<App />);
    expect(
      screen.getByRole("heading", { name: "LanguageApp" }),
    ).toBeInTheDocument();
    expect(screen.getByText(/@languageapp\/core/)).toBeInTheDocument();
  });

  it("shows a loading state while Auth0 initialises", () => {
    mockAuth0({ isLoading: true });
    render(<App />);
    expect(screen.getByText("Loading…")).toBeInTheDocument();
    expect(screen.queryByRole("button")).not.toBeInTheDocument();
  });

  it("offers login when signed out and redirects to Auth0 on click", () => {
    const auth = mockAuth0({});
    render(<App />);
    fireEvent.click(screen.getByRole("button", { name: "Log in" }));
    expect(auth.loginWithRedirect).toHaveBeenCalledOnce();
  });

  it("shows a login error from Auth0", () => {
    mockAuth0({ error: new Error("access_denied") });
    render(<App />);
    expect(screen.getByRole("alert")).toHaveTextContent(
      "Login problem: access_denied",
    );
  });

  it("shows the signed-in user and logs out back to this origin", () => {
    const auth = mockAuth0({
      isAuthenticated: true,
      user: { email: "reon@example.com" },
    });
    render(<App />);
    expect(
      screen.getByText("Signed in as reon@example.com"),
    ).toBeInTheDocument();
    fireEvent.click(screen.getByRole("button", { name: "Log out" }));
    expect(auth.logout).toHaveBeenCalledWith({
      logoutParams: { returnTo: window.location.origin },
    });
  });

  it("shows the audience of the access token for our API", async () => {
    mockAuth0({
      isAuthenticated: true,
      user: { email: "reon@example.com" },
      getAccessTokenSilently: vi.fn().mockResolvedValue(
        fakeJwt({
          aud: ["https://api.languageapp", "https://x/userinfo"],
          exp: 2_000_000_000,
        }),
      ),
    });
    render(<App />);
    fireEvent.click(screen.getByRole("button", { name: "Check access token" }));
    expect(
      await screen.findByText("https://api.languageapp, https://x/userinfo"),
    ).toBeInTheDocument();
  });

  it("reports when no access token can be obtained", async () => {
    mockAuth0({
      isAuthenticated: true,
      user: { email: "reon@example.com" },
      getAccessTokenSilently: vi
        .fn()
        .mockRejectedValue(new Error("Missing Refresh Token")),
    });
    render(<App />);
    fireEvent.click(screen.getByRole("button", { name: "Check access token" }));
    expect(await screen.findByRole("alert")).toHaveTextContent(
      "Missing Refresh Token",
    );
  });
});
