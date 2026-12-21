import { render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { AccountInfo } from "./AccountInfo";
import { type MeState, useMe } from "./useMe";

// The component is tested against fixed states; the HTTP part is covered in apiClient.test.ts.
vi.mock("./useMe", () => ({ useMe: vi.fn() }));

function mockMe(state: MeState) {
  vi.mocked(useMe).mockReturnValue(state);
}

describe("AccountInfo", () => {
  it("shows a loading state", () => {
    mockMe({ status: "loading" });
    render(<AccountInfo />);
    expect(screen.getByText("Loading your account…")).toBeInTheDocument();
  });

  it("shows the plan and features from the backend", () => {
    mockMe({
      status: "loaded",
      me: {
        id: "u1",
        plan: "FREE",
        features: ["EXTRA_SESSIONS", "PHOTO_IMPORT"],
      },
    });
    render(<AccountInfo />);
    expect(screen.getByText("FREE")).toBeInTheDocument();
    expect(
      screen.getByText("EXTRA_SESSIONS, PHOTO_IMPORT"),
    ).toBeInTheDocument();
  });

  it("reports when the account cannot be loaded", () => {
    mockMe({ status: "error", message: "HTTP 401" });
    render(<AccountInfo />);
    expect(screen.getByRole("alert")).toHaveTextContent(
      "Could not load your account: HTTP 401",
    );
  });
});
